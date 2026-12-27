using System;
using System.IO;
using System.Net;
using System.Threading.Tasks;
using System.Diagnostics;
namespace Vortex {
    static class LaunchChecks {
        static void Expect(bool value,string label) {
            if(!value)throw new Exception(label);
            Console.WriteLine("PASS "+label);
        }
        public static void Main(){
            if(Directory.Exists(Runtime.Data))throw new Exception("Test requires a clean scratch folder");
            Directory.CreateDirectory(Runtime.Engine);
            File.WriteAllText(Runtime.Exe,"stand-in; never executed");
            Directory.CreateDirectory(Path.Combine(Runtime.Data,"libraries"));
            Runtime.Init();
            Browser.VerifyCatalog().GetAwaiter().GetResult();
            Expect((int)ServicePointManager.SecurityProtocol==0,"Windows TLS defaults even with Prism installed");
            int attempts=0,opens=0;
            Action<string,string,bool> dispatch=(mode,name,vanilla)=>{
                Expect(Runtime.Arguments(mode,name,vanilla).Contains("--launch Vortex"),"Vortex instance selected");
                opens++;
            };
            Func<string[],Task> fail=mod=>{attempts++;throw new WebException("Simulated TLS refusal",WebExceptionStatus.SecureChannelFailure);};
            Runtime.Start("offline","Player",false,2,Console.WriteLine,dispatch,fail).GetAwaiter().GetResult();
            Expect(opens==1&&attempts==0,"Offline handoff without cache, Sodium or network");
            Runtime.Start("online","Player",false,1,Console.WriteLine,dispatch,fail).GetAwaiter().GetResult();
            Expect(opens==2&&attempts==6,"Online handoff survives TLS failure");
            var watch=Stopwatch.StartNew();
            Runtime.Start("online","Player",false,1,Console.WriteLine,dispatch,m=>Task.Delay(30000),50).GetAwaiter().GetResult();
            Expect(opens==3&&watch.ElapsedMilliseconds<2000,"Slow CDN cannot hold up launch");
            string mods=Path.Combine(Runtime.Game,"mods");
            File.WriteAllText(Path.Combine(mods,"unrelated.jar"),"keep");
            File.WriteAllText(Path.Combine(mods,"vortex-managed-sodium.jar"),"corrupt");
            Runtime.Start("offline","",false,1,Console.WriteLine,dispatch,fail).GetAwaiter().GetResult();
            Expect(opens==4&&attempts==6&&!File.Exists(Path.Combine(mods,"vortex-managed-sodium.jar"))&&File.Exists(Path.Combine(mods,"unrelated.jar")),"Corrupt Sodium isolated; user mod untouched");
            Expect(Runtime.Arguments("offline","",false).Contains("--offline="),"Blank name stays offline");
        }
    }
}