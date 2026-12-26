import base64, json, os, sys, urllib.request, urllib.error

TOKEN = open('/workspace/keys/gh.token').read().strip()
REPO = 'mohamed8omara/canteen-app'
API = 'https://api.github.com/repos/' + REPO
ROOT = '/workspace/app'
SKIP = {'.git', 'build'}

def call(method, url, data=None, raw=None, ctype='application/json'):
    if raw is not None:
        body = raw
    elif data is not None:
        body = json.dumps(data).encode()
    else:
        body = None
    req = urllib.request.Request(url, data=body, method=method)
    req.add_header('Authorization', 'Bearer ' + TOKEN)
    req.add_header('Accept', 'application/vnd.github+json')
    if body is not None:
        req.add_header('Content-Type', ctype)
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            return r.status, json.loads(r.read().decode() or '{}')
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode() or '{}')

def files():
    out = []
    for dirpath, dirnames, filenames in os.walk(ROOT):
        dirnames[:] = [d for d in dirnames if d not in SKIP]
        for f in filenames:
            p = os.path.join(dirpath, f)
            rel = os.path.relpath(p, ROOT)
            if rel.startswith('build/'):
                continue
            out.append((rel, p))
    return out

st, main = call('GET', API + '/git/ref/heads/main')
if st != 200:
    print('main ref error', st, main.get('message')); sys.exit(1)
main_sha = main['object']['sha']
st, commit = call('GET', API + '/git/commits/' + main_sha)
base_tree = commit['tree']['sha']
print('main', main_sha[:10], 'tree', base_tree[:10])

entries = []
for rel, p in files():
    with open(p, 'rb') as fh:
        content = fh.read()
    if rel == 'build.sh':
        mode = '100755'
    else:
        mode = '100644'
    try:
        text = content.decode('utf-8')
        entries.append({'path': 'alkanten/' + rel, 'mode': mode, 'type': 'blob',
                        'content': text})
    except UnicodeDecodeError:
        st, blob = call('POST', API + '/git/blobs', {
            'content': base64.b64encode(content).decode(), 'encoding': 'base64'})
        if st not in (200, 201):
            print('blob error', rel, st, blob.get('message')); sys.exit(1)
        entries.append({'path': 'alkanten/' + rel, 'mode': mode, 'type': 'blob',
                        'sha': blob['sha']})
print('files', len(entries))

st, tree = call('POST', API + '/git/trees', {'base_tree': base_tree, 'tree': entries})
if st not in (200, 201):
    print('tree error', st, tree.get('message')); sys.exit(1)
st, new_commit = call('POST', API + '/git/commits', {
    'message': 'الكانتين | AL KANTEN 0.1 — إعادة بناء بالتصميم الجديد وحسابات كاملة',
    'tree': tree['sha'], 'parents': [main_sha]})
if st not in (200, 201):
    print('commit error', st, new_commit.get('message')); sys.exit(1)
sha = new_commit['sha']
print('commit', sha[:10])

for ref in ('refs/heads/alkanten', 'refs/tags/v0.1'):
    st, res = call('POST', API + '/git/refs', {'ref': ref, 'sha': sha})
    print(ref, st, res.get('ref', res.get('message')))

notes = open('/workspace/app/CHANGELOG.md', encoding='utf-8').read()
st, rel = call('POST', API + '/releases', {
    'tag_name': 'v0.1', 'name': 'v0.1 — الكانتين | AL KANTEN',
    'body': notes, 'draft': False, 'prerelease': False, 'target_commitish': sha})
print('release', st, rel.get('html_url', rel.get('message')))
if st not in (200, 201):
    sys.exit(1)

apk = '/workspace/app/build/alkanten-0.1-10.apk'
upload = rel['upload_url'].split('{')[0]
with open(apk, 'rb') as fh:
    data = fh.read()
req = urllib.request.Request(upload + '?name=' + os.path.basename(apk), data=data, method='POST')
req.add_header('Authorization', 'Bearer ' + TOKEN)
req.add_header('Content-Type', 'application/vnd.android.package-archive')
try:
    with urllib.request.urlopen(req, timeout=120) as r:
        asset = json.loads(r.read().decode())
        print('asset', r.status, asset.get('browser_download_url'))
except urllib.error.HTTPError as e:
    print('upload failed', e.code, e.read().decode()[:300])
