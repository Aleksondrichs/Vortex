using System;
using System.IO;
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
                ServicePointManager.SecurityProtocol = SecurityProtocolType.Tls12;
                using (var web = new WebClient()) {
                    web.Headers[HttpRequestHeader.UserAgent] = "VortexClient/0.2";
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
            Directory.CreateDirectory(Path.Combine(Game,"mods"));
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
            if(!pattern.IsMatch(cfg)) throw new InvalidDataException("Set memory in the instance settings.");
            if(gib!=Memory()) AtomicWrite(Settings,pattern.Replace(cfg,"MaxMemAlloc="+(gib*1024)));
            if(name.Length>0) AtomicWrite(LastName,name);
        }
        public static string Arguments(string mode,string name) {
            var args="-d \""+Data+"\"";
            if(mode=="settings") return args;
            args+=" --launch Vortex";
            if(mode=="offline") {
                if(!Regex.IsMatch(name,@"\A[A-Za-z0-9_]{1,16}\z"))
                    throw new ArgumentException("Enter your Minecraft name for offline play (1–16 characters).");
                args+=" --offline "+name;
            }
            return args;
        }
        public static void Open(string mode,string name) {
            var start=new ProcessStartInfo(Exe,Arguments(mode,name));
            start.WorkingDirectory=Engine;
            start.UseShellExecute=false;
            Process.Start(start);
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

    sealed class Home : Form {
        readonly Color white=Color.FromArgb(245,243,255), hint=Color.FromArgb(180,177,204);
        Label status;
        TextBox name;
        NumericUpDown memory;
        bool busy;
        Button play, offline, settings;
        Label Caption(string text,int x,int y,int w,int h,float size,Color color, bool bold=false) {
            var l=new Label{Text=text,Location=new Point(x,y),Size=new Size(w,h),Font=new Font("Segoe UI",size,bold?FontStyle.Bold:FontStyle.Regular),ForeColor=color,BackColor=Color.Transparent};
            Controls.Add(l); return l;
        }
        Button ActionButton(string text,int x,int y,int w,int h,Color bg,Action action) {
            var b=new Button{Text=text,Location=new Point(x,y),Size=new Size(w,h),FlatStyle=FlatStyle.Flat,BackColor=bg,ForeColor=white,Font=new Font("Segoe UI",10,FontStyle.Bold),Cursor=Cursors.Hand};
            b.FlatAppearance.BorderSize=0;
            b.Click+=(sender,e)=>{try {action();}catch(Exception ex){status.Text=ex.Message;}};
            Controls.Add(b);return b;
        }
        protected override void OnPaint(PaintEventArgs e) {
            var g=e.Graphics;
            g.SmoothingMode=SmoothingMode.AntiAlias;
            using(var brush=new LinearGradientBrush(new Rectangle(0,0,760,190),Color.FromArgb(38,28,76),Color.FromArgb(77,42,158),15f))
                g.FillRectangle(brush,0,0,760,190);
            for(int i=0;i<17;i++) using(var pen=new Pen(Color.FromArgb(30+i*5,210,177,255),2)) {
                int dx=i*7;
                g.DrawLines(pen,new[]{new Point(394+dx,-6),new Point(522+dx,166-i*3),new Point(661+dx,-6)});
            }
        }
        public Home() {
            Text="Vortex Client";
            ClientSize=new Size(760,482); FormBorderStyle=FormBorderStyle.FixedSingle;
            MaximizeBox=false;StartPosition=FormStartPosition.CenterScreen;
            DoubleBuffered=true;BackColor=Color.FromArgb(19,18,29);
            Font=new Font("Segoe UI",10);
            Caption("MINECRAFT   /   JAVA EDITION",32,30,360,22,10,hint,true);
            Caption("VORTEX",27,49,360,76,42,white,true);
            Caption("1.21.11     •     Fabric 0.18.6     •     Windows x64",34,135,380,28,11,white);
            var muted=Color.FromArgb(51,47,70);
            Caption("PLAY",32,214,180,22,10,hint,true);
            Caption("OFFLINE PLAYER NAME",348,214,230,22,10,hint,true);
            Caption("RAM  /  GB",596,214,134,22,10,hint,true);
            name=new TextBox{MaxLength=16,Location=new Point(350,248),Width=215,BackColor=muted,ForeColor=white,Font=new Font("Segoe UI",14),BorderStyle=BorderStyle.FixedSingle};
            if(File.Exists(Runtime.LastName)) name.Text=File.ReadAllText(Runtime.LastName);
            Controls.Add(name);
            memory=new NumericUpDown{Minimum=2,Maximum=16,Value=Runtime.Memory(),Location=new Point(598,248),Width=125,BackColor=muted,ForeColor=white,Font=new Font("Segoe UI",14)};
            Controls.Add(memory);
            play=ActionButton("Play online",35,244,275,50,Color.FromArgb(108,64,222),()=>Launch("online"));
            offline=ActionButton("Play offline",35,305,275,47,muted,()=>Launch("offline"));
            settings=ActionButton("Accounts & settings",350,305,214,47,muted,()=>Launch("settings"));
            ActionButton("Game files",597,305,126,47,muted,()=>Process.Start("explorer.exe","\""+Runtime.Game+"\""));
            status=Caption(File.Exists(Runtime.Exe)?"Ready. Use Play online for the first game download.":"First launch downloads portable Prism for account and game services. Click Play online to begin.",32,378,694,55,11,white);
            Caption("VORTEX   /   0.2      •      Launch engine: Prism Launcher 12.0.0",32,446,680,24,9,hint);
            FormClosing+=(sender,e)=>{if(busy && e.CloseReason==CloseReason.UserClosing)e.Cancel=true;};
        }
        async void Launch(string mode) {
            if(busy)return;
            busy=true;
            play.Enabled=offline.Enabled=settings.Enabled=false;
            try {
                string player=name.Text.Trim();
                Runtime.Arguments(mode,player);
                if(mode=="offline" && (!File.Exists(Runtime.Exe)||!Directory.Exists(Path.Combine(Runtime.Data,"libraries"))))
                    throw new InvalidOperationException("Run Play online once to install the game and verify your account.");
                Runtime.Save((int)memory.Value,player);
                status.Text="Preparing your launcher...";
                await Runtime.Prepare(n=>status.Text=n<0?"Verifying and unpacking Prism...":"Downloading Prism   "+n+"%");
                Runtime.Open(mode,player);
                status.Text="Launch requested. Complete any sign-in or download prompts in Prism.";
            } catch(Exception ex){status.Text=ex.Message;}
            finally {busy=false;play.Enabled=offline.Enabled=settings.Enabled=true;}
        }
    }
}
