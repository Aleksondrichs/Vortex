using System;
using System.IO;
using System.Collections.Generic;
using System.IO.Compression;
using System.Diagnostics;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Net;
using System.Linq;
using System.Security.Cryptography;
using System.Text;
using System.Text.RegularExpressions;
using System.Threading;
using System.Threading.Tasks;
using System.Windows.Forms;

namespace Vortex {
    internal static class Runtime {
        public static readonly string Root = AppDomain.CurrentDomain.BaseDirectory;
        public static readonly string Data = Path.Combine(Root, "data");
        public static readonly string Instance = Path.Combine(Data, @"instances\Vortex");
        public static readonly string Game = Path.Combine(Instance,"minecraft");
        public static readonly string Engine = Path.Combine(Root, @"engine\12.0.0");
        public static readonly string Exe = Path.Combine(Engine, "prismlauncher.exe");
        public static readonly string Settings = Path.Combine(Instance,"instance.cfg");
        public static readonly string LastName = Path.Combine(Data,"offline-name.txt");
        const string Download = "https://github.com/PrismLauncher/PrismLauncher/releases/download/12.0.0/PrismLauncher-Windows-MinGW-w64-Portable-12.0.0.zip";

        static string Hash(string file) {
            using (var h = SHA256.Create())
            using (var stream = File.OpenRead(file))
                return BitConverter.ToString(h.ComputeHash(stream)).Replace("-","").ToLowerInvariant();
        }
        public static async Task Prepare(Action<int> progress) {
            if (File.Exists(Exe)) return;
            Directory.CreateDirectory(Path.GetDirectoryName(Engine));
            string temp = Engine + "-" + Guid.NewGuid().ToString("N");
            Directory.CreateDirectory(temp);
            try {
                string zip = Path.Combine(temp, "prism.zip");
                string stage = Path.Combine(temp, "unpack");
                using (var web = new WebClient()) {
                    web.Headers[HttpRequestHeader.UserAgent] = "VortexClient/0.4.0";
                    web.DownloadProgressChanged += (sender,e) => progress(e.ProgressPercentage);
                    await web.DownloadFileTaskAsync(new Uri(Download), zip);
                }
                progress(-1);
                await Task.Run(delegate {
                    if (Hash(zip) != File.ReadAllText(Path.Combine(Root,"engine.sha256")).Trim())
                        throw new InvalidDataException("Prism package verification failed. Please retry setup.");
                    ZipFile.ExtractToDirectory(zip,stage);
                    var program = Directory.GetFiles(stage,"prismlauncher.exe",SearchOption.AllDirectories).Single();
                    if (Directory.Exists(Engine)) Directory.Move(Engine,temp+"-previous");
                    Directory.Move(Path.GetDirectoryName(program),Engine);
                });
            } finally { if (Directory.Exists(temp)) Directory.Delete(temp,true); }
        }
        public static void AtomicWrite(string path, string value) {
            var temp = path+"."+Guid.NewGuid().ToString("N")+".tmp";
            File.WriteAllText(temp,value,new UTF8Encoding(false));
            try {
                if (File.Exists(path)) File.Replace(temp,path,null);
                else File.Move(temp,path);
            } finally { if(File.Exists(temp)) File.Delete(temp); }
        }
        public static void Init() {
            // The installed engine fast path also needs modern OS TLS defaults.
            ServicePointManager.SecurityProtocol=(SecurityProtocolType)0;
            ServicePointManager.DefaultConnectionLimit=6;
            Directory.CreateDirectory(Path.Combine(Game,"mods"));
            var clean=Path.Combine(Data,@"instances\Vanilla12111");
            Directory.CreateDirectory(Path.Combine(clean,"minecraft"));
            if(!File.Exists(Path.Combine(clean,"instance.cfg"))) AtomicWrite(Path.Combine(clean,"instance.cfg"),
                "[General]\r\nInstanceType=OneSix\r\nname=Vanilla 1.21.11\r\n");
            var config=Path.Combine(Data,"prismlauncher.cfg");
            if(!File.Exists(config)) AtomicWrite(config,
                "[General]\r\nAutomaticJavaSwitch=true\r\nAutomaticJavaDownload=true\r\nUserAskedAboutAutomaticJavaDownload=true\r\nLanguage=en_US\r\n");
            if(!File.Exists(Settings)) AtomicWrite(Settings,
                "[General]\r\nInstanceType=OneSix\r\nname=Vortex 1.21.11\r\niconKey=default\r\nOverrideMemory=true\r\nMinMemAlloc=512\r\nMaxMemAlloc=3072\r\n");
        }
        public static int Memory() {
            var m=Regex.Match(File.ReadAllText(Settings),@"(?m)^MaxMemAlloc=(\d+)");
            int mb;
            return m.Success && int.TryParse(m.Groups[1].Value,out mb) ? Math.Max(2,Math.Min(16,mb/1024)) : 3;
        }
        public static void Save(int gib,string name) {
            string cfg=File.ReadAllText(Settings);
            var pattern=new Regex(@"(?m)^MaxMemAlloc=[^\r\n]*");
            if(gib!=Memory()){
                if(pattern.IsMatch(cfg)) AtomicWrite(Settings,pattern.Replace(cfg,"MaxMemAlloc="+(gib*1024)));
                else if(cfg.Contains("[General]")) AtomicWrite(Settings,cfg.Replace("[General]","[General]\r\nOverrideMemory=true\r\nMaxMemAlloc="+(gib*1024)));
            }
            AtomicWrite(LastName,name);
        }
        public static string Arguments(string mode,string name,bool vanilla=false) {
            var args="-d \""+Data+"\"";
            if(mode=="settings") return args;
            args+=vanilla?" --launch Vanilla12111":" --launch Vortex";
            if(mode=="offline") {
                if(name.Length>0&&!Regex.IsMatch(name,@"\A[A-Za-z0-9_]{1,16}\z"))
                    throw new ArgumentException("Enter your Minecraft name for offline play (1–16 characters).");
                args+=name.Length==0?" --offline=\"\"":" --offline "+name;
            }
            return args;
        }
        public static void Open(string mode,string name,bool vanilla=false) {
            var start=new ProcessStartInfo(Exe,Arguments(mode,name,vanilla));
            start.WorkingDirectory=Engine;
            start.UseShellExecute=false;
            Process.Start(start);
        }
        public static async Task<string> Start(string mode,string player,bool vanilla,int preset,
            Action<string> note,Action<string,string,bool> open,Func<string[],Task> download=null,int waitMs=4500){
            Arguments(mode,player,vanilla);
            bool offline=mode=="offline";
            if(offline && (!File.Exists(Exe)||!Directory.Exists(Path.Combine(Data,"libraries"))))
                throw new InvalidOperationException("Run Play online once to install Minecraft and verify your account.");
            if(!offline)await Prepare(n=>note(n<0?"Verifying and unpacking Prism...":"Downloading Prism   "+n+"%"));
            string result="Sent to Prism.";
            if(mode!="settings"&&!vanilla){
                int actual=await Packs.Apply(preset,offline,note,download,waitMs);
                result=actual==Packs.Count(preset)?"Launching Vortex.":"Launching with "+actual+" of "+Packs.Count(preset)+" extras. Missing mods retry on the next online launch.";
            }
            open(mode,player,vanilla);
            return result;
        }
        [STAThread] public static int Main(string[] args) {
            bool first;
            using(var guard=new Mutex(true,@"Local\VortexClientLauncher12111",out first)) {
                if(!first) return 2;
                try {
                    Init();
                    if(args.Length==1 && args[0]=="--prepare") {
                        Prepare(delegate(int value){}).GetAwaiter().GetResult();
                        return File.Exists(Exe)?0:1;
                    }
                    if(args.Length==1 && args[0]=="--check-performance"){
                        foreach(var preset in new int[]{2,0,1,2})
                            if(Packs.Apply(preset,preset!=2,Console.WriteLine,null,90000).GetAwaiter().GetResult()!=Packs.Count(preset))
                                throw new IOException("Incomplete performance test download");
                        return 0;
                    }
                    Application.EnableVisualStyles();
                    Application.SetCompatibleTextRenderingDefault(false);
                    Application.Run(new Home());
                    return 0;
                } catch(Exception error) {
                    if(args.Length>0) File.WriteAllText(Path.Combine(Root,"setup-error.txt"),error.ToString());
                    else MessageBox.Show(error.Message,"Vortex");
                    return 1;
                }
            }
        }
    }


    internal static class Packs {
        static readonly string Cache=Path.Combine(Runtime.Data,"performance");
        static readonly string Mods=Path.Combine(Runtime.Game,"mods");
        public static readonly string[][] List=File.ReadAllLines(Path.Combine(Runtime.Root,"performance.lock"))
            .Where(s=>s.Length>0).Select(s=>s.Split('|')).ToArray();
        public static int Count(int preset){return preset==0?0:preset==1?Math.Min(6,List.Length):List.Length;}
        static string Cached(string[] mod){return Path.Combine(Cache,mod[2]+".jar");}
        static string Installed(string[] mod){return Path.Combine(Mods,"vortex-managed-"+mod[0]+".jar");}
        static bool Valid(string path,string digest){
            if(!File.Exists(path))return false;
            using(var h=SHA512.Create())
            using(var file=File.OpenRead(path))
                return BitConverter.ToString(h.ComputeHash(file)).Replace("-","").ToLowerInvariant()==digest;
        }
        static readonly SemaphoreSlim slots=new SemaphoreSlim(4);
        static readonly Dictionary<string,Task> pending=new Dictionary<string,Task>();
        static async Task Fetch(string[] mod){
            await slots.WaitAsync().ConfigureAwait(false);
            string dest=Cached(mod);
            string tmp=dest+"."+Guid.NewGuid().ToString("N")+".tmp";
            try {
                using(var web=new WebClient())
                using(var deadline=new CancellationTokenSource(20000))
                using(deadline.Token.Register(web.CancelAsync)){
                    web.Headers[HttpRequestHeader.UserAgent]="Aleksondrichs/Vortex-Launcher/0.4.0";
                    await web.DownloadFileTaskAsync(new Uri(mod[1]),tmp).ConfigureAwait(false);
                }
                if(!Valid(tmp,mod[2]))throw new InvalidDataException("Invalid package");
                if(File.Exists(dest))File.Replace(tmp,dest,null);else File.Move(tmp,dest);
            } catch(Exception e) {
                Debug.WriteLine(mod[0]+": "+e.GetType().Name);
            } finally {
                slots.Release();
                try{File.Delete(tmp);}catch(IOException){}
            }
        }
        static Task Download(string[] mod){
            lock(pending){
                Task t;
                if(!pending.TryGetValue(mod[2],out t)||t.IsCompleted)
                    pending[mod[2]]=t=Task.Run(()=>Fetch(mod));
                return t;
            }
        }
        // Only the foreground transaction touches the game folder. Late downloads
        // finish into the cache and are picked up on the next launch.
        public static async Task<int> Apply(int preset,bool offline,Action<string> progress,
            Func<string[],Task> download=null,int waitMs=4500){
            Directory.CreateDirectory(Cache);
            var requested=List.Take(Count(preset)).ToArray();
            var installed=new HashSet<string>();
            foreach(var mod in List){
                if(mod.Length!=3||!Regex.IsMatch(mod[0],"^[a-z0-9-]+$")||
                    !mod[1].StartsWith("https://cdn.modrinth.com/data/",StringComparison.Ordinal)||
                    !Regex.IsMatch(mod[2],"^[0-9a-f]{128}$"))throw new InvalidDataException("Invalid package manifest");
                if(Valid(Installed(mod),mod[2]))installed.Add(mod[0]);
            }
            if(!offline){
                var missing=requested.Where(m=>!installed.Contains(m[0])&&!Valid(Cached(m),m[2])).ToArray();
                if(missing.Length>0){
                    progress("Preparing optional mods…");
                    var fetch=download??Download;
                    var batch=Task.WhenAll(missing.Select(async m=>{
                        try{await fetch(m).ConfigureAwait(false);}
                        catch(Exception e){Debug.WriteLine(e.GetType().Name);}
                    }));
                    await Task.WhenAny(batch,Task.Delay(waitMs));
                }
            }
            var active=new HashSet<string>(requested.Where(m=>installed.Contains(m[0])||Valid(Cached(m),m[2])).Select(m=>m[0]));
            if(!active.Contains("cloth-config")){
                active.Remove("moreculling");
                active.Remove("fastquit");
            }
            var changed=new Stack<Action>();
            try{
                foreach(var mod in List){
                    string target=Installed(mod),source=Cached(mod);
                    if(File.Exists(target)&&!installed.Contains(mod[0])){
                        // Preserve damaged managed jars outside the load path.
                        string saved=target+"."+Guid.NewGuid().ToString("N")+".disabled";
                        File.Move(target,saved);changed.Push(()=>File.Move(saved,target));
                    }
                    if(installed.Contains(mod[0])&&!active.Contains(mod[0])){
                        if(!Valid(source,mod[2])){
                            string tmp=source+"."+Guid.NewGuid().ToString("N")+".tmp";
                            File.Copy(target,tmp);
                            if(File.Exists(source))File.Replace(tmp,source,null);else File.Move(tmp,source);
                        }
                        File.Delete(target);changed.Push(()=>File.Copy(source,target));
                    }else if(active.Contains(mod[0])&&!installed.Contains(mod[0])){
                        string stage=target+"."+Guid.NewGuid().ToString("N")+".tmp";
                        try {
                            File.Copy(source,stage);
                            if(!Valid(stage,mod[2]))throw new IOException("Package changed");
                            File.Move(stage,target);changed.Push(()=>File.Delete(target));
                        } finally {if(File.Exists(stage))File.Delete(stage);}
                    }
                }
            }catch{
                while(changed.Count>0)changed.Pop()();
                throw;
            }
            return active.Count;
        }
    }

    internal static class Skyline {
        static void Box(Graphics g,int color,int x,int y,int w,int h){
            using(var b=new SolidBrush(Color.FromArgb(255,Color.FromArgb(color))))g.FillRectangle(b,x,y,w,h);
        }
        static void Pine(Graphics g,int x,int y,int size,int shadow,int light){
            Box(g,shadow,x-size,y-size*9,size*2,size*10);
            for(int i=0;i<9;i++){
                int r=1+(i%3)+i/3;
                Box(g,shadow,x-r*size,y-(11-i)*size,2*r*size,size);
                Box(g,light,x+(r-1)*size,y-(11-i)*size,size,size);
            }
        }
        static void Island(Graphics g,Random r,int x,int y,int n,int unit){
            for(int col=-n;col<=n;col++){
                int depth=(n-Math.Abs(col))*2/3+r.Next(1,5);
                int rise=(int)(Math.Sin(col*.56)*1.8);
                for(int row=0;row<depth;row++){
                    int[] tones={0x172044,0x24355b,0x162542,0x30446e,0x1d2c53};
                    int c=row==0 ? (col%3==0?0x45f0d7:0x24bba8) :row==1?0x146378:tones[r.Next(tones.Length)];
                    if(row>depth-3 && row>2)c=0x141d3a;
                    Box(g,c,x+col*unit,y+(row+rise)*unit,unit,unit);
                }
            }
        }
        public static Bitmap Make(){
            var bmp=new Bitmap(920,318);
            using(var g=Graphics.FromImage(bmp)){
                var random=new Random(31);
                using(var sky=new LinearGradientBrush(new Rectangle(0,0,920,318),Color.FromArgb(18,30,81),Color.FromArgb(92,208,235),90f))g.FillRectangle(sky,0,0,920,318);
                for(int i=0;i<165;i++){
                    int x=random.Next(900),y=random.Next(155),r=random.Next(1,4);
                    Box(g,0x9fe5fa,x,y,r,r);
                    if(i%18==0){Box(g,0xfffcf5,x-3,y,8,2);Box(g,0xfffcf5,x,y-3,2,8);}
                }
                for(int i=0;i<5;i++)using(var glow=new SolidBrush(Color.FromArgb(19,116,237,255))){
                    int d=102+i*24;g.FillEllipse(glow,409-d/2,112-d/2,d,d);}
                for(int y=-11;y<=11;y++){
                    int width=(int)Math.Sqrt(132-y*y)*4;
                    Box(g,y<6?0xfff8d7:0xffe6c6,409-width,112+y*4,width*2,4);
                }
                for(int i=0;i<22;i++){
                    int x=random.Next(580),y=random.Next(70,174);
                    using(var fog=new SolidBrush(Color.FromArgb(55,195,222,255)))g.FillRectangle(fog,x,y,random.Next(24,128),4);
                }
                for(int layer=0;layer<3;layer++){
                    int tone=new[]{0x497baa,0x375983,0x293f6b}[layer];
                    for(int i=0;i<117;i++){
                        int h=(int)(158+layer*33+29*Math.Sin(i*.154+layer*6.8)+15*Math.Cos(i*.34+layer)+random.Next(5));
                        h=h/8*8;
                        Box(g,tone,i*8,h,8,320-h);
                    }
                }
                Island(g,random,521,130,13,4);
                Pine(g,509,128,4,0x162f52,0x1b747c);
                Pine(g,543,124,3,0x182c51,0x246e81);
                Island(g,random,359,209,18,6);
                for(int i=0;i<5;i++)Box(g,i%2==0?0x3aaecf:0x70def4,387+i*4,210+i%2*4,4,120);
                Pine(g,308,216,6,0x102541,0x197281);
                Pine(g,441,208,4,0x0f3149,0x158685);
                // Stepped gate, luminous opening and hanging lanterns
                Box(g,0x0a1630,344,133,44,74);
                Box(g,0x1fd3e5,350,140,32,67);
                Box(g,0x217aa7,354,144,24,63);
                for(int i=0;i<6;i++)Box(g,0x394765,337,137+i*12,8,10);
                Box(g,0x16253f,331,125,70,10);
                Box(g,0x49e5e9,331,122,70,3);
                for(int i=0;i<4;i++)Box(g,0x192645,340+i*5,117-i*5,52-i*10,5);
                for(int i=0;i<2;i++){int x=332+i*62;Box(g,0x22334b,x,135,2,15);Box(g,0xffb459,x-2,149,7,10);Box(g,0xffef99,x,150,3,8);}
                for(int i=0;i<8;i++)Pine(g,random.Next(244),random.Next(268,325),random.Next(6,14),0x111e38,0x264470);
                using(var fade=new LinearGradientBrush(new Rectangle(0,0,360,318),Color.FromArgb(217,7,15,37),Color.FromArgb(0,7,15,37),0f))g.FillRectangle(fade,0,0,360,318);
                using(var fade=new LinearGradientBrush(new Rectangle(0,230,920,90),Color.FromArgb(0,8,16,32),Color.FromArgb(222,8,16,32),90f))g.FillRectangle(fade,0,230,920,90);
            }
            return bmp;
        }
    }

    sealed class Home : Form {
        static readonly Color bg=Color.FromArgb(11,16,27),panel=Color.FromArgb(23,33,51),
            muted=Color.FromArgb(36,51,74),accent=Color.FromArgb(82,226,229),ink=Color.FromArgb(8,29,44),
            white=Color.FromArgb(240,247,255),hint=Color.FromArgb(162,185,211);
        readonly Bitmap art=Skyline.Make();
        readonly string file=Path.Combine(Runtime.Data,"launcher-options.txt");
        int page,profile,preset=1;
        bool busy,minimize=true;
        Label status;
        TextBox name;
        NumericUpDown memory;
        string player="",message="";
        int ram;
        readonly string[] presets={"Base","Balanced","Performance"};
        readonly string[] profiles={"Vortex   •   Fabric","Vanilla   •   No mods"};
        static Color Mix(Color c,int n){return Color.FromArgb(Math.Min(255,c.R+n),Math.Min(255,c.G+n),Math.Min(255,c.B+n));}
        Label Caption(string text,int x,int y,int w,int h,float size,Color color, bool bold=false) {
            var l=new Label{Text=text,Location=new Point(x,y),Size=new Size(w,h),Font=new Font("Segoe UI",size,bold?FontStyle.Bold:FontStyle.Regular),ForeColor=color,BackColor=Color.Transparent,UseMnemonic=false};
            Controls.Add(l); return l;
        }
        Button ButtonAt(string text,int x,int y,int w,int h,Color color,Action action) {
            var b=new Button{Text=text,Location=new Point(x,y),Size=new Size(w,h),FlatStyle=FlatStyle.Flat,BackColor=color,ForeColor=color==accent?ink:white,Font=new Font("Segoe UI",10,FontStyle.Bold),Cursor=Cursors.Hand,UseVisualStyleBackColor=false};
            b.FlatAppearance.BorderSize=0;b.FlatAppearance.MouseOverBackColor=Mix(color,18);
            b.Click+=(sender,e)=>{if(busy)return;try{action();}catch(Exception ex){Note(ex.Message);}};
            Controls.Add(b);return b;
        }
        void Note(string value){message=value;status.Text=value;}
        static void Rect(Graphics g,Color c,int x,int y,int w,int h){
            using(var b=new SolidBrush(c))g.FillRectangle(b,x,y,w,h);
        }
        protected override void OnPaint(PaintEventArgs e) {
            var g=e.Graphics;
            Rect(g,panel,0,0,980,66);
            Rect(g,accent,274+page*120,63,106,3);
            using(var pen=new Pen(accent,5))g.DrawLines(pen,new[]{new Point(31,21),new Point(44,45),new Point(58,21)});
            Rect(g,Color.White,42,21,6,6);
            if(page==0){
                g.DrawImageUnscaled(art,30,88);
                Rect(g,Color.FromArgb(240,15,24,44),634,104,300,286);
                for(int i=0;i<3;i++){
                    int x=30+i*312;
                    Rect(g,panel,x,426,296,133);
                    Rect(g,new[]{accent,Color.FromArgb(134,157,255),Color.FromArgb(247,181,110)}[i],x,426,296,3);
                }
            }else{
                Rect(g,panel,30,157,920,402);
                Rect(g,muted,487,185,1,345);
            }
            Rect(g,muted,30,581,920,1);
        }
        void Folder(string path){
            Directory.CreateDirectory(path);
            Process.Start("explorer.exe","\""+path+"\"");
        }
        void Save(){
            if(memory!=null&&!memory.IsDisposed)ram=(int)memory.Value;
            if(name!=null&&!name.IsDisposed)player=name.Text.Trim();
            Runtime.Save(ram,player);
            Runtime.AtomicWrite(file,profile+"\n"+preset+"\n"+(minimize?"1":"0"));
        }
        void Render(int next) {
            SuspendLayout();
            while(Controls.Count>0)Controls[0].Dispose();
            name=null;memory=null;page=next;
            Caption("VORTEX",69,18,170,34,16,white,true);
            string[] tabs={"Play","Options","Performance"};
            for(int i=0;i<3;i++){
                int dest=i;
                ButtonAt(tabs[i],274+i*120,10,106,44,i==page?muted:panel,()=>{Save();Render(dest);});
            }
            ButtonAt("Mods",672,14,119,37,muted,()=>{using(var view=new Browser())view.ShowDialog(this);});
            ButtonAt("Accounts  ↗",807,14,143,37,muted,()=>Launch("settings"));
            status=Caption(message,28,596,790,42,10,hint);
            Caption("VORTEX   0.4.0",838,596,121,26,10,accent,true);
            if(page==0)PlayPage();else if(page==1)Options();else Performance();
            ResumeLayout();Invalidate(true);
        }
        void PlayPage(){
            Caption("JAVA EDITION    /    1.21.11",56,133,298,25,11,accent,true);
            Caption("VORTEX",49,160,287,85,40,white,true);
            Caption(profile==0?"Fabric Edition":"Original Minecraft.",56,245,250,42,12,white);
            ButtonAt("Open game folder   ↗",56,337,196,40,muted,()=>Folder(profile==0?Runtime.Game:Path.Combine(Runtime.Data,@"instances\Vanilla12111\minecraft")));
            Caption("LAUNCH SETTINGS",655,121,255,24,11,white,true);
            Caption("Instance",655,165,83,23,10,hint);
            ButtonAt(profiles[profile]+"  ›",740,156,174,36,muted,()=>{profile=1-profile;Save();Render(0);});
            Caption("Preset",655,208,83,23,10,hint);
            ButtonAt(profile==1?"Vanilla":presets[preset]+"  ›",740,199,174,36,muted,()=>{if(profile==1){Note("Vanilla uses no mods.");return;}preset=(preset+1)%3;Save();Render(0);});
            Caption(profile==1?"Separate worlds   /   No Fabric":ram+" GB RAM    /    "+Packs.Count(preset)+" extra packages",656,248,255,28,10,hint);
            ButtonAt("▶    PLAY ONLINE",655,278,259,46,accent,()=>Launch("online"));
            ButtonAt("Play offline",655,331,259,39,muted,()=>Launch("offline"));
            string[] titles={"Performance","Item textures","Launcher options"};
            string[] descriptions={Packs.List.Length+" optional packages","Options → Item PNGs in game","Memory, offline name and more"};
            string[] calls={"Choose a preset  →","Open texture folders  ↗","Edit preferences  →"};
            for(int i=0;i<3;i++){
                int x=46+i*312,n=i;
                Caption(titles[i],x,443,258,28,13,white,true);
                Caption(descriptions[i],x,474,266,25,10,hint);
                ButtonAt(calls[i],x,506,264,36,muted,()=>{if(n==1)Folder(Path.Combine(Runtime.Game,@"config\vortex\items"));else Render(n==0?2:1);});
            }
        }
        void Options(){
            Caption("Launcher options",30,90,620,49,22,white,true);
            Caption("OFFLINE PLAYER NAME",55,189,382,24,10,accent,true);
            name=new TextBox{MaxLength=16,Location=new Point(58,221),Width=386,BackColor=muted,ForeColor=white,Font=new Font("Segoe UI",14),BorderStyle=BorderStyle.FixedSingle,Text=player};
            Controls.Add(name);
            Caption("Optional. Leave blank to use Prism’s offline name prompt.",55,262,407,48,10,hint);
            Caption("VORTEX MEMORY   /   GB",55,329,386,24,10,accent,true);
            memory=new NumericUpDown{Minimum=2,Maximum=16,Value=ram,Location=new Point(58,362),Width=130,BackColor=muted,ForeColor=white,Font=new Font("Segoe UI",14)};
            Controls.Add(memory);
            Caption("3–4 GB is a good starting point.",55,406,400,38,10,hint);
            ButtonAt("Save and return",58,482,386,45,accent,()=>{Save();message="Preferences saved.";Render(0);});
            Caption("BEHAVIOR & STORAGE",520,189,400,25,10,accent,true);
            ButtonAt("Minimize on play     "+(minimize?"ON":"OFF"),522,221,390,40,muted,()=>{minimize=!minimize;Save();Render(1);});
            ButtonAt("Game logs   ↗",522,287,390,40,muted,()=>Folder(Path.Combine(Runtime.Game,"logs")));
            ButtonAt("Vortex profiles   ↗",522,338,390,40,muted,()=>Folder(Path.Combine(Runtime.Game,@"config\vortex")));
            ButtonAt("Prism settings & accounts   ↗",522,389,390,40,muted,()=>Launch("settings"));
            Caption("Sign-in and game downloads use portable Prism 12.0.0. Vortex updates keep your existing profile.",520,471,392,70,10,hint);
        }
        void Performance(){
            Caption("Performance presets",30,90,650,49,22,white,true);
            for(int i=0;i<3;i++){
                int p=i;
                ButtonAt(presets[i]+"    /    "+Packs.Count(i)+" extra packages",56,189+i*68,397,48,i==preset?accent:muted,()=>{profile=0;preset=p;Save();Render(2);});
            }
            Caption("Online play automatically retries missing extras. Offline play uses installed and cached mods. Missing downloads never require you to switch presets.",55,401,395,102,10,hint);
            ButtonAt("Back to Play",56,505,397,36,muted,()=>Render(0));
            Caption("INCLUDED WITH "+presets[preset].ToUpperInvariant(),516,182,397,26,10,accent,true);
            string[] details={"Sodium   /   terrain renderer","Lithium   /   game logic","FerriteCore   /   memory","ImmediatelyFast   /   UI and rendering","EntityCulling   /   hidden geometry","Dynamic FPS   /   background load","Cloth Config   /   settings library","More Culling   /   block faces","FastQuit   /   world saving","ThreadTweak   /   worker scheduling"};
            for(int i=0;i<Packs.Count(preset);i++)Caption(details[i],517,215+i*28,415,26,10,white);
            if(preset==0)Caption("Vortex and Fabric API. Choose the Vanilla instance on Play for servers that require unmodified Minecraft.",517,224,370,116,11,hint);
        }
        public Home() {
            Text="Vortex Client   /   Minecraft 1.21.11";
            ClientSize=new Size(980,644); FormBorderStyle=FormBorderStyle.FixedSingle;
            MaximizeBox=false;StartPosition=FormStartPosition.CenterScreen;
            DoubleBuffered=true;BackColor=bg;
            Font=new Font("Segoe UI",10);
            ram=Runtime.Memory();
            if(File.Exists(Runtime.LastName))player=File.ReadAllText(Runtime.LastName);
            if(File.Exists(file)){
                var values=File.ReadAllLines(file);
                if(values.Length>=3){
                    profile=values[0]=="1"?1:0;
                    preset=values[1]=="0"?0:values[1]=="2"?2:1;
                    minimize=values[2]=="1";
                }
            }
            message="First launch requires internet. Choose Vanilla if the server forbids mods.";
            Render(0);
            FormClosing+=(sender,e)=>{if(busy && e.CloseReason==CloseReason.UserClosing)e.Cancel=true;};
            FormClosed+=(sender,e)=>art.Dispose();
        }
        async void Launch(string mode) {
            if(busy)return;
            busy=true;
            try {
                Save();
                Note("Preparing your launcher...");
                Note(await Runtime.Start(mode,player,profile==1,preset,Note,Runtime.Open));
                if(minimize && mode!="settings")WindowState=FormWindowState.Minimized;
            } catch(Exception ex){Note(ex.Message);}
            finally {busy=false;}
        }
    }

    internal sealed class Browser : Form {
        sealed class ApiClient:WebClient {
            protected override WebRequest GetWebRequest(Uri uri){
                var req=(HttpWebRequest)base.GetWebRequest(uri);
                req.AllowAutoRedirect=false;
                req.Timeout=15000;
                return req;
            }
        }
        public class CFResult<T>{public T[] data;}
        public class CFProject{public int id;public string name,summary;public bool? allowModDistribution;}
        public class CFDep{public int modId,relationType;}
        public class CFHash{public int algo;public string value;}
        public class CFFile{public int id,releaseType,modId;public string fileName,downloadUrl;public string[] gameVersions;public CFHash[] hashes;public CFDep[] dependencies;}
        readonly TextBox apiKey=new TextBox{UseSystemPasswordChar=true};
        async Task<T[]> CurseGet<T>(string path){
            using(var web=new ApiClient{Encoding=Encoding.UTF8}){
                web.Headers["x-api-key"]=apiKey.Text.Trim();
                var raw=await web.DownloadStringTaskAsync("https://api.curseforge.com/v1/mods/"+path);
                return Json<CFResult<T>>(raw).data;
            }
        }
        async Task<Release> CurseFile(int id){
            var files=await CurseGet<CFFile>(id+"/files?gameVersion=1.21.11&modLoaderType=4");
            foreach(var file in files){
                if(file.modId!=id||file.releaseType!=1||String.IsNullOrEmpty(file.downloadUrl)||!file.gameVersions.Contains("1.21.11")||!file.gameVersions.Contains("Fabric"))continue;
                var url=new Uri(file.downloadUrl);
                if(url.Scheme!="https"||!url.Host.EndsWith(".forgecdn.net",StringComparison.OrdinalIgnoreCase)||!file.fileName.EndsWith(".jar"))continue;
                var sha=file.hashes.FirstOrDefault(x=>x.algo==1);
                if(sha==null||!Regex.IsMatch(sha.value,"^[a-fA-F0-9]{40}$"))continue;
                return new Release{project_id="cf"+id,id=file.id.ToString(),version_type="release",version_number=file.fileName,loaders=new[]{"fabric"},game_versions=file.gameVersions,
                    files=new[]{new Asset{filename=file.fileName,url=file.downloadUrl,hashes=new Dictionary<string,string>{{"sha1",sha.value.ToLowerInvariant()}}}},
                    dependencies=file.dependencies.Where(d=>d.relationType==3).Select(d=>new Dep{dependency_type="required",project_id="cf"+d.modId}).ToArray()};
            }
            return null;
        }
        async Task Curse(){
            if(String.IsNullOrWhiteSpace(apiKey.Text)){status.Text="Enter your authorized CurseForge API key in the masked field. It is not saved.";return;}
            Clear();status.Text="Checking CurseForge files...";
            var hits=await CurseGet<CFProject>("search?gameId=432&classId=6&gameVersion=1.21.11&modLoaderType=4&pageSize=10&searchFilter="+Uri.EscapeDataString(query.Text.Trim()));
            foreach(var hit in hits){
                if(hit.allowModDistribution==false)continue;
                var r=await CurseFile(hit.id);
                if(r==null)continue;
                choices.Add(r);descriptions.Add(hit.name+"\nCurseForge  /  Fabric 1.21.11\n\n"+hit.summary+"\n\n"+r.version_number);
                results.Items.Add(hit.name);
            }
            status.Text=choices.Count+" directly downloadable CurseForge matches. Verify client support before installing.";
            if(choices.Count>0)results.SelectedIndex=0;
        }
        const string API="https://api.modrinth.com/v2/";
        const string Filter="?loaders=%5B%22fabric%22%5D&game_versions=%5B%221.21.11%22%5D&include_changelog=false";
        static readonly string Mods=Path.Combine(Runtime.Game,"mods");
        public class Hit {public string project_id,title,author,description,client_side;}
        public class Search {public Hit[] hits;}
        public class Asset {public string filename,url;public Dictionary<string,string> hashes;public bool primary;}
        public class Dep {public string dependency_type,project_id,version_id;}
        public class Release {
            public string id,project_id,version_number,version_type,name;
            public string[] game_versions,loaders;
            public Asset[] files;
            public Dep[] dependencies;
            public Asset Jar(){return files.Where(f=>f.filename.EndsWith(".jar")&&((project_id.StartsWith("cf")&&f.hashes.ContainsKey("sha1")&&new Uri(f.url).Host.EndsWith(".forgecdn.net"))||(f.url.StartsWith("https://cdn.modrinth.com/data/"+project_id+"/",StringComparison.Ordinal)&&f.hashes.ContainsKey("sha512")))).OrderByDescending(f=>f.primary).FirstOrDefault();}
            public bool Compatible(){return game_versions.Contains("1.21.11")&&loaders.Contains("fabric")&&version_type=="release"&&Jar()!=null;}
        }
        public class Meta {public string id,version;}
        readonly TextBox query=new TextBox();
        readonly ListBox results=new ListBox();
        readonly Label info=new Label(),status=new Label();
        readonly Button action=new Button();
        readonly List<Release> choices=new List<Release>();
        readonly List<string> descriptions=new List<string>();
        readonly List<string> paths=new List<string>();
        bool working;
        static T Json<T>(string text){return new System.Web.Script.Serialization.JavaScriptSerializer{MaxJsonLength=16000000}.Deserialize<T>(text);}
        static WebClient Client(){
            var w=new WebClient{Encoding=Encoding.UTF8};
            w.Headers[HttpRequestHeader.UserAgent]="Aleksondrichs/Vortex-Launcher/0.4";
            return w;
        }
        static async Task<T> Get<T>(string endpoint){
            using(var w=Client())return Json<T>(await w.DownloadStringTaskAsync(API+endpoint));
        }
        internal static async Task VerifyCatalog(){
            var r=await Find("mOgUt4GM");
            if(r==null||!r.Compatible()||r.project_id!="mOgUt4GM")throw new IOException("Missing Mod Menu release");
            Console.WriteLine("MOD_MENU "+r.version_number);
            r.loaders=new[]{"forge"};
            if(r.Compatible())throw new IOException("Accepted Forge");
            r.loaders=new[]{"fabric"};r.game_versions=new[]{"1.21.10"};
            if(r.Compatible())throw new IOException("Accepted wrong Minecraft version");
        }
        static async Task<Release> Find(string project){
            var versions=await Get<Release[]>("project/"+Uri.EscapeDataString(project)+"/version"+Filter);
            return versions.FirstOrDefault(v=>v.Compatible());
        }
        static Meta ReadMeta(string path){
            using(var z=ZipFile.OpenRead(path)){
                var entry=z.GetEntry("fabric.mod.json");
                if(entry==null||entry.Length>1048576)return null;
                using(var reader=new StreamReader(entry.Open()))return Json<Meta>(reader.ReadToEnd());
            }
        }
        void Add(Control c,int x,int y,int w,int h,string text){
            c.SetBounds(x,y,w,h);c.Text=text;c.BackColor=Color.FromArgb(29,44,65);c.ForeColor=Color.White;
            if(c is Button)((Button)c).FlatStyle=FlatStyle.Flat;
            Controls.Add(c);
        }
        void Btn(string label,int x,int width,Func<Task> run){
            var b=new Button();Add(b,x,18,width,34,label);
            b.Click+=async (sender,e)=>await Run(run);
        }
        async Task Run(Func<Task> run){
            if(working)return;
            working=true;results.Enabled=false;query.Enabled=false;
            try{await run();}
            catch(Exception e){status.Text=e.Message;}
            finally{working=false;results.Enabled=true;query.Enabled=true;}
        }
        void Clear(){
            results.Items.Clear();paths.Clear();choices.Clear();descriptions.Clear();info.Text="";action.Visible=false;
        }
        public Browser(){
            Text="Vortex   /   Fabric 1.21.11   /   Mods";
            Font=new Font("Segoe UI",10);BackColor=Color.FromArgb(12,19,32);
            ClientSize=new Size(850,548);FormBorderStyle=FormBorderStyle.FixedDialog;MaximizeBox=false;
            StartPosition=FormStartPosition.CenterParent;
            Add(query,18,22,225,30,"");
            Btn("Search Modrinth",253,151,Discover);
            Btn("Mod Menu",414,107,async delegate{
                Clear();status.Text="Checking Mod Menu releases...";
                var r=await Find("mOgUt4GM");
                if(r==null){status.Text="No stable compatible Mod Menu release found.";return;}
                choices.Add(r);descriptions.Add("Mod Menu by TerraformersMC\n\n"+r.version_number+"\n\nReview to install. Restart Minecraft to use the in-game Mods menu.");
                results.Items.Add("Mod Menu");results.SelectedIndex=0;status.Text="Modrinth / Fabric 1.21.11";
            });
            Btn("Installed",531,123,Installed);
            Btn("Last runtime",664,166,Report);
            Add(results,18,72,393,345,"");results.IntegralHeight=false;results.HorizontalScrollbar=true;
            Add(info,425,72,406,281,"");info.Padding=new Padding(12);info.AutoEllipsis=true;
            Add(action,425,367,406,50,"Install");action.Visible=false;
            Add(status,18,431,813,44,"Search for a Fabric mod or inspect your local files.");
            action.Click+=async (s,e)=>await Run(Choose);
            query.KeyDown+=async(s,e)=>{if(e.KeyCode==Keys.Enter){e.SuppressKeyPress=true;await Run(Discover);}};
            results.SelectedIndexChanged+=(s,e)=>{
                int i=results.SelectedIndex;if(i<0)return;
                info.Text=descriptions[i];
                action.Visible=choices.Count>0||paths.Count>0;
                action.Text=choices.Count>0?"Review installation":paths.Count>0&&paths[i].EndsWith(".disabled")?"Enable on restart":"Disable on restart";
            };
            FormClosing+=(s,e)=>{if(working)e.Cancel=true;};
            Add(new Label(),18,498,202,25,"CurseForge key (session)");
            Add(apiKey,226,496,376,27,"");
            var curse=new Button();Add(curse,612,492,218,35,"Search CurseForge");
            curse.Click+=async(s,e)=>await Run(Curse);
            Shown+=async(s,e)=>await Run(Installed);
        }
        async Task Discover(){
            Clear();status.Text="Checking release files for Fabric 1.21.11...";
            var facets=Uri.EscapeDataString("[[\"project_type:mod\"],[\"categories:fabric\"],[\"versions:1.21.11\"],[\"client_side!=unsupported\"]]");
            var response=await Get<Search>("search?limit=12&facets="+facets+"&query="+Uri.EscapeDataString(query.Text.Trim()));
            foreach(var h in response.hits){
                if(h.client_side=="unsupported")continue;
                var r=await Find(h.project_id);
                if(r==null)continue;
                choices.Add(r);
                descriptions.Add(h.title+"   /   "+h.author+"\n"+r.version_number+"   •   Fabric 1.21.11\n\n"+h.description+"\n\n"+r.Jar().filename);
                results.Items.Add(h.title+"   ·   "+r.version_number);
            }
            status.Text=choices.Count+" matching releases from the first 12 search results.";
            if(choices.Count>0)results.SelectedIndex=0;
        }
        Task Installed(){
            Clear();
            foreach(var path in Directory.GetFiles(Mods).Where(f=>f.EndsWith(".jar")||f.EndsWith(".jar.disabled"))){
                string title=Path.GetFileName(path);
                try{var meta=ReadMeta(path);if(meta!=null)title=meta.id+"   "+meta.version;}catch(Exception){title+=" (unreadable)";}
                paths.Add(path);descriptions.Add(title+"\n\n"+path+"\n\nFile status only. Check Last runtime for loaded IDs.");
                results.Items.Add((path.EndsWith(".disabled")?"OFF   ":"ON    ")+title);
            }
            status.Text="Close Minecraft before changing files. Managed extras follow the Performance preset.";
            if(paths.Count>0)results.SelectedIndex=0;
            return Task.FromResult(0);
        }
        Task Report(){
            Clear();var path=Path.Combine(Runtime.Game,@"config\vortex\loaded-mods.txt");
            if(!File.Exists(path)){status.Text="No report yet. Launch Vortex 0.4 first.";return Task.FromResult(0);}
            foreach(string row in File.ReadAllLines(path)){descriptions.Add("Reported by Fabric at startup\n\n"+row);results.Items.Add(row);}
            status.Text="Last recorded Fabric session   /   "+File.GetLastWriteTime(path)+"   /   "+results.Items.Count+" entries";
            return Task.FromResult(0);
        }
        async Task Resolve(Release r,Dictionary<string,Release> plan){
            if(plan.Count>32||!r.Compatible()||!Regex.IsMatch(r.project_id,"^[A-Za-z0-9]+$"))throw new IOException("Unsupported dependency");
            if(plan.ContainsKey(r.project_id)){
                if(plan[r.project_id].id!=r.id)throw new IOException("Conflicting dependency versions");
                return;
            }
            if((r.project_id=="P7dR8mSH"||r.project_id=="cf306612")&&File.Exists(Path.Combine(Mods,"fabric-api.jar")))return;
            plan.Add(r.project_id,r);
            foreach(var d in r.dependencies.Where(d=>d.dependency_type=="required")){
                if(d.project_id==null)throw new IOException("Unsupported external dependency");
                var dep=r.project_id.StartsWith("cf") && r.files[0].hashes.ContainsKey("sha1")?await CurseFile(int.Parse(d.project_id.Substring(2))):d.version_id==null?await Find(d.project_id):await Get<Release>("version/"+Uri.EscapeDataString(d.version_id));
                if(dep==null||dep.project_id!=d.project_id)throw new IOException("Missing compatible dependency");
                await Resolve(dep,plan);
            }
        }
        async Task Choose(){
            int i=results.SelectedIndex;if(i<0)return;
            if(paths.Count>0){
                string p=paths[i],n=Path.GetFileName(p);
                if(n.StartsWith("vortex-managed-")||n.StartsWith("VortexClient-")||n=="fabric-api.jar")throw new IOException("Managed file. Use the launcher preset or Vanilla instead.");
                File.Move(p,p.EndsWith(".disabled")?p.Substring(0,p.Length-9):p+".disabled");
                await Installed();return;
            }
            status.Text="Checking dependencies...";
            var plan=new Dictionary<string,Release>();
            await Resolve(choices[i],plan);
            if(plan.Count==0){status.Text="Included with Vortex.";return;}
            if(MessageBox.Show(this,"Install these executable mods?\n\n"+string.Join("\n",plan.Values.Select(v=>v.Jar().filename))+"\n\nClose the game first. Restart to apply.","Review downloads",MessageBoxButtons.OKCancel)!=DialogResult.OK){status.Text="Cancelled.";return;}
            string stage=Directory.CreateDirectory(Path.Combine(Runtime.Data,Guid.NewGuid().ToString("N"))).FullName;
            var files=new List<string>();var added=new Stack<string>();
            try{
                var ids=new HashSet<string>();
                foreach(string p in Directory.GetFiles(Mods,"*.jar")){
                    var meta=ReadMeta(p);if(meta!=null)ids.Add(meta.id);
                }
                foreach(var release in plan.Values){
                    var asset=release.Jar();
                    status.Text="Verifying "+asset.filename;
                    var tmp=Path.Combine(stage,"store-"+release.project_id+".jar");
                    using(var w=Client())await w.DownloadFileTaskAsync(asset.url,tmp);
                    bool cf=asset.hashes.ContainsKey("sha1")&&!asset.hashes.ContainsKey("sha512");
                    using(var sha=cf?(HashAlgorithm)SHA1.Create():SHA512.Create())using(var stream=File.OpenRead(tmp))
                        if(BitConverter.ToString(sha.ComputeHash(stream)).Replace("-","").ToLowerInvariant()!=asset.hashes[cf?"sha1":"sha512"])throw new IOException("Checksum mismatch");
                    var meta=ReadMeta(tmp);
                    if(meta==null||String.IsNullOrEmpty(meta.id))throw new IOException("Missing Fabric metadata");
                    if(!ids.Add(meta.id)){
                        if(release==choices[i])throw new IOException("Already installed: "+meta.id);
                        continue;
                    }
                    if(Packs.List.Any(m=>m[1].Contains("/data/"+release.project_id+"/")))throw new IOException("This package is managed by Performance. Select Balanced or Performance there.");
                    files.Add(tmp);
                }
                foreach(var path in files){
                    string dest=Path.Combine(Mods,Path.GetFileName(path));
                    File.Move(path,dest);added.Push(dest);
                }
                await Installed();status.Text="Installed. Restart Minecraft to load.";
            }catch{while(added.Count>0)File.Delete(added.Pop());throw;}
            finally{Directory.Delete(stage,true);}
        }
    }
}
