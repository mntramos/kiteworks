// Builds catalog/apps.json from catalog/sources.json plus the newest GitHub release of each repo.
// Needs `gh` (logged in) and aapt2 from the Android SDK. Run: npm run catalog
import { execFileSync } from 'node:child_process'
import { createHash } from 'node:crypto'
import {
  existsSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  readdirSync,
  rmSync,
  statSync,
  writeFileSync,
} from 'node:fs'
import { homedir, tmpdir } from 'node:os'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const RAW_BASE = 'https://raw.githubusercontent.com/mntramos/kiteworks/main'
const REPO_OWNER = 'mntramos'
const problems = []

const sources = JSON.parse(readFileSync(path.join(root, 'catalog/sources.json'), 'utf8'))
const entries = []
const seenIds = new Set()
const seenPackages = new Set()

function fail(id, message) {
  problems.push(`${id}: ${message}`)
}

function gh(args, options = {}) {
  return execFileSync('gh', args, { encoding: 'utf8', stdio: ['ignore', 'pipe', 'pipe'], ...options })
}

function compareVersions(a, b) {
  const pa = a.split('.').map(Number)
  const pb = b.split('.').map(Number)
  for (let i = 0; i < 3; i++) if (pa[i] !== pb[i]) return pa[i] - pb[i]
  return 0
}

function findAapt2() {
  let sdk = process.env.ANDROID_HOME
  if (!sdk) {
    const local = path.join(root, 'local.properties')
    if (existsSync(local)) {
      sdk = readFileSync(local, 'utf8').match(/^sdk\.dir=(.+)$/m)?.[1]?.trim()
    }
  }
  sdk ??= path.join(homedir(), 'Library/Android/sdk')
  const buildTools = path.join(sdk, 'build-tools')
  const versions = readdirSync(buildTools)
    .filter((v) => /^\d+\.\d+\.\d+$/.test(v))
    .sort(compareVersions)
    .reverse()
  for (const v of versions) {
    const bin = path.join(buildTools, v, 'aapt2')
    if (existsSync(bin)) return bin
  }
  throw new Error(`aapt2 not found under ${buildTools}`)
}

const aapt2 = findAapt2()

for (const source of sources.apps) {
  const id = source.id
  try {
    if (!/^[a-z0-9][a-z0-9-]*$/.test(id)) throw new Error('id must be lowercase letters, digits, and dashes')
    if (seenIds.has(id)) throw new Error('duplicate id')
    seenIds.add(id)
    if (!/^[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+$/.test(source.repo)) throw new Error(`bad repo "${source.repo}"`)
    if (!source.name || !source.tagline || !Array.isArray(source.description) || !source.description.length) {
      throw new Error('name, tagline, and description are required')
    }

    let release
    try {
      const releases = JSON.parse(gh(['api', `repos/${source.repo}/releases?per_page=1`]))
      release = releases[0]
    } catch (error) {
      throw new Error(`cannot read releases (${error.stderr?.trim() || error.message})`)
    }
    if (!release) throw new Error('no releases yet')

    const apks = (release.assets ?? []).filter((a) => a.name.toLowerCase().endsWith('.apk'))
    if (apks.length !== 1) {
      throw new Error(`release ${release.tag_name} has ${apks.length} .apk assets, expected 1`)
    }
    const asset = apks[0]
    if (asset.state !== 'uploaded') throw new Error(`asset ${asset.name} is not uploaded`)
    if (!new RegExp(`^https://github\\.com/${REPO_OWNER}/[^/]+/releases/download/[^/]+/[^/]+\\.apk$`).test(asset.browser_download_url)) {
      throw new Error(`unexpected apk URL ${asset.browser_download_url}`)
    }

    const dir = mkdtempSync(path.join(tmpdir(), 'kiteworks-catalog-'))
    let badging
    let apkPath
    try {
      gh(['release', 'download', release.tag_name, '--repo', source.repo, '--pattern', asset.name, '--dir', dir, '--clobber'])
      apkPath = path.join(dir, asset.name)
      if (!existsSync(apkPath)) throw new Error(`download of ${asset.name} produced no file`)
      if (statSync(apkPath).size !== asset.size) throw new Error(`${asset.name} size does not match the release asset`)
      badging = execFileSync(aapt2, ['dump', 'badging', apkPath], { encoding: 'utf8', maxBuffer: 32 * 1024 * 1024 })

      const pkg = badging.match(/^package: name='([^']+)' versionCode='(\d+)' versionName='([^']*)'/m)
      if (!pkg) throw new Error('aapt2 found no package info')
      const [, packageId, versionCodeRaw, versionName] = pkg
      const versionCode = Number(versionCodeRaw)
      if (!/^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$/.test(packageId)) throw new Error(`bad package id ${packageId}`)
      if (seenPackages.has(packageId)) throw new Error(`duplicate package id ${packageId}`)
      seenPackages.add(packageId)
      if (!versionCode || !versionName) throw new Error('release APK has no versionCode/versionName')
      const minSdk = Number(badging.match(/^(?:min)?[sS]dkVersion:'(\d+)'/m)?.[1] ?? 0)
      if (!minSdk) throw new Error('aapt2 found no minSdk')

      // `gh api` returns raw snake_case JSON, unlike `gh release view --json`.
      const updatedAt = release.published_at ?? release.created_at
      if (!updatedAt) throw new Error('release has no publish date')

      const sha256 = createHash('sha256').update(readFileSync(apkPath)).digest('hex')
      const digest = asset.digest?.replace(/^sha256:/, '')
      if (digest && digest !== sha256) throw new Error('downloaded APK does not match the GitHub sha256 digest')

      // Optional: release APKs carry adaptive-icon XML, so icons are not extracted from them.
      if (source.icon && (!existsSync(path.join(root, source.icon)) || statSync(path.join(root, source.icon)).size === 0)) {
        throw new Error(`missing icon ${source.icon}`)
      }

      const screenshots = []
      for (const shot of source.screenshots ?? []) {
        const file = path.join(root, shot.file)
        if (!existsSync(file) || statSync(file).size === 0) throw new Error(`missing screenshot ${shot.file}`)
        if (!shot.alt) throw new Error(`screenshot ${shot.file} has no alt text`)
        screenshots.push({ url: `${RAW_BASE}/${shot.file}`, alt: shot.alt })
      }

      entries.push({
        id,
        name: source.name,
        category: source.category ?? '',
        tagline: source.tagline,
        description: source.description,
        packageId,
        repo: `https://github.com/${source.repo}`,
        versionName,
        versionCode,
        minSdk,
        prerelease: Boolean(release.prerelease),
        apkUrl: asset.browser_download_url,
        releaseUrl: release.html_url,
        sha256,
        sizeBytes: asset.size,
        updatedAt,
        releaseNotes: (release.body ?? '').replace(/\r\n/g, '\n').trim(),
        iconUrl: source.icon ? `${RAW_BASE}/${source.icon}` : null,
        screenshots,
      })
    } finally {
      rmSync(dir, { recursive: true, force: true })
    }
  } catch (error) {
    fail(id, error.message)
  }
}

if (problems.length) {
  console.error(`catalog failed:\n  ${problems.join('\n  ')}`)
  process.exit(1)
}

mkdirSync(path.join(root, 'catalog'), { recursive: true })
writeFileSync(path.join(root, 'catalog/apps.json'), JSON.stringify({ schema: 1, apps: entries }, null, 2) + '\n')
for (const app of entries) {
  const mb = (app.sizeBytes / 1e6).toFixed(1)
  console.log(`${app.id} ${app.versionName} (${app.versionCode}) ${mb} MB, ${app.iconUrl ? 'icon' : 'no icon'}, ${app.screenshots.length} shots${app.prerelease ? ', prerelease' : ''}`)
}
console.log(`catalog/apps.json: ${entries.length} apps OK`)
