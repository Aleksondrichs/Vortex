"""List available client releases for manual lockfile review. Never installs anything."""
import json, urllib.request, urllib.parse
query = urllib.parse.urlencode(dict(loaders='["fabric"]',game_versions='["1.21.11"]',include_changelog='false'))
for project in ("sodium lithium ferrite-core immediatelyfast entityculling moreculling dynamic-fps "
                "enhanced-block-entities badoptimizations noisium krypton modernfix fastquit "
                "cloth-config scalablelux sodium-extra c2me-fabric memoryleakfix fps-reducer "
                "threadtweak faster-random vmp debugify").split():
    try:
        req=urllib.request.Request('https://api.modrinth.com/v2/project/'+project+'/version?'+query,
                                   headers={'User-Agent':'Aleksondrichs/Vortex-compatibility/0.3'})
        with urllib.request.urlopen(req,timeout=10) as response:
            versions=json.load(response)
        v=next(x for x in versions if x['version_type']=='release')
        f=next(x for x in v['files'] if x['primary'])
        deps=[d['project_id'] for d in v['dependencies'] if d['dependency_type']=='required']
        print('CANDIDATE',project,v['project_id'],v['version_number'],','.join(deps) or '-',f['url'],f['hashes']['sha512'])
    except Exception as e:
        print('MISSING',project,str(e))
