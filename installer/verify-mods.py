from pathlib import Path
import hashlib, urllib.request, json, zipfile
out = Path('build/performance')
out.mkdir(parents=True,exist_ok=True)
for record in Path('installer/performance.lock').read_text().splitlines():
    name,url,digest=record.split('|')
    assert url.startswith('https://cdn.modrinth.com/data/')
    req=urllib.request.Request(url,headers={'User-Agent':'Aleksondrichs/Vortex-compatibility/0.3'})
    with urllib.request.urlopen(req,timeout=45) as response:
        payload=response.read()
    if hashlib.sha512(payload).hexdigest()!=digest:
        raise ValueError(name)
    jar=out/(name+'.jar')
    jar.write_bytes(payload)
    with zipfile.ZipFile(jar) as archive:
        manifest=json.loads(archive.read("fabric.mod.json"))
        print("CHECKED",name,manifest['version'],manifest.get('depends'))
