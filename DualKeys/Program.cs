using System.Runtime.InteropServices;
using DroidOSS.Core;
using DroidOSS.ViGEm;

class Dual : Form {
 [DllImport("user32.dll",SetLastError=true)] static extern bool RegisterRawInputDevices(ref Device d,uint count,uint size);
 [DllImport("user32.dll")] static extern uint GetRawInputData(nint h,uint cmd,out Raw data,ref uint size,uint header);
 [StructLayout(LayoutKind.Sequential)] struct Device {public ushort page,usage; public uint flags; public nint target;}
 [StructLayout(LayoutKind.Sequential)] struct Raw {public uint type,size; public nint device,param; public ushort scan,flags,reserved,key; public uint msg,extra;}
 readonly nint[] ids=new nint[2];
 readonly HashSet<Keys>[] down=[new(),new()];
 readonly Label[] status=[new(),new()];
 readonly ViGEmPadBackend pads=new();
 static readonly Keys[] buttons=[Keys.Up,Keys.Down,Keys.Left,Keys.Right,Keys.Enter,Keys.Back,Keys.C,Keys.V,Keys.Q,Keys.E,Keys.None,Keys.None,Keys.J,Keys.K,Keys.U,Keys.I];
 static PadState Map(HashSet<Keys> k){
 short Axis(Keys a,Keys b)=>(short)((Convert.ToInt32(k.Contains(a))-Convert.ToInt32(k.Contains(b)))*32767);
 var p=new PadState{ThumbLX=Axis(Keys.D,Keys.A),ThumbLY=Axis(Keys.W,Keys.S),ThumbRX=Axis(Keys.L,Keys.H),ThumbRY=Axis(Keys.Y,Keys.N),LeftTrigger=(byte)(k.Contains(Keys.Z)?255:0),RightTrigger=(byte)(k.Contains(Keys.X)?255:0)};
 for(int i=0;i<16;i++) if(buttons[i]!=Keys.None && k.Contains(buttons[i]))p.Buttons|=(ushort)(1<<i);
 return p;
 }
 Dual(){
 Text="DualKeys  /  droidOSS"; ClientSize=new(580,370); BackColor=Color.FromArgb(17,24,39); ForeColor=Color.White; Font=new("Segoe UI",11); StartPosition=FormStartPosition.CenterScreen;
 void Put(Label l,int y,string s){l.SetBounds(24,y,535,34);l.Text=s;Controls.Add(l);}
 Put(new Label{Font=new("Segoe UI",16,FontStyle.Bold)},18,"DualKeys    /    Local co-op");
 Put(new Label(),62,"Press F1 on keyboard 1, then F1 on keyboard 2.");
 for(int i=0;i<2;i++){status[i].ForeColor=Color.Aquamarine;Put(status[i],104+i*38,"");ShowPad(i);}
 Put(new Label(),190,"WASD   Left stick       HLYN   Right stick       Arrows   D-pad");
 Put(new Label(),223,"J K U I   A B X Y          Q E   LB RB                 Z X   LT RT");
 Put(new Label(),256,"Enter   Start       Backspace   Back       C V   L3 R3");
 Put(new Label{ForeColor=Color.Gold},310,"F12 resets both pads. Original keyboard input stays active.");
 }
 void ShowPad(int i){var p=Map(down[i]);status[i].Text=$"P{i+1}    "+(ids[i]==0?"Waiting for F1":$"Connected     {(GamepadButtons)p.Buttons}    LS {p.ThumbLX},{p.ThumbLY}    RT {p.RightTrigger} LT {p.LeftTrigger}");}
 protected override void OnShown(EventArgs e){
 base.OnShown(e);var d=new Device{page=1,usage=6,flags=0x2100,target=Handle};
 if(!RegisterRawInputDevices(ref d,1,16)){MessageBox.Show("Raw Input unavailable");Close();}
 }
 void ResetPads(){for(int i=0;i<2;i++){down[i].Clear();ids[i]=0;pads.Disconnect(i);ShowPad(i);}}
 protected override void WndProc(ref Message m){
 try{
 if(m.Msg==0xfe && m.WParam==2 && ids.Contains(m.LParam))ResetPads();
 uint size=40;
 if(m.Msg==0xff && GetRawInputData(m.LParam,0x10000003,out var r,ref size,24)==40 && r.type==1 && r.device!=0){
 var key=(Keys)r.key;bool press=(r.flags&1)==0;int i=Array.IndexOf(ids,r.device);
 if(key==Keys.F12 && press && i>=0)ResetPads();
 else if(key==Keys.F1 && press && i<0 && ContainsFocus && (i=Array.IndexOf(ids,(nint)0))>=0){pads.Connect(i);ids[i]=r.device;ShowPad(i);}
 else if(i>=0 && (buttons.Contains(key)||"WASDHLYNZX".Contains((char)r.key)) && (press?down[i].Add(key):down[i].Remove(key))){pads.Submit(i,Map(down[i]));ShowPad(i);}
 }
 }catch(Exception ex){MessageBox.Show(ex.Message);Close();return;}
 base.WndProc(ref m);
 }
 protected override void OnFormClosed(FormClosedEventArgs e){pads.Dispose();base.OnFormClosed(e);}
 [DllImport("xinput1_4.dll")]static extern uint XInputGetState(int i,out State s);
 [StructLayout(LayoutKind.Sequential)]struct State{public uint seq;public PadState pad;}
 [STAThread]static int Main(string[] args){
 try{
 if(args.Contains("--test")){
 using var driver=new ViGEmPadBackend();
 var free=Enumerable.Range(0,4).Where(i=>XInputGetState(i,out _)!=0).ToArray();
 driver.Connect(0);driver.Connect(1);Thread.Sleep(750);
 driver.Submit(0,Map([Keys.W,Keys.J]));driver.Submit(1,Map([Keys.S,Keys.K]));Thread.Sleep(150);
 var seen=free.Select(i=>XInputGetState(i,out var s)==0?s.pad:default).ToArray();
 return seen.Any(p=>p.ThumbLY==32767&&p.Buttons==4096)&&seen.Any(p=>p.ThumbLY==-32767&&p.Buttons==8192)?0:2;
 }
 ApplicationConfiguration.Initialize();Application.Run(new Dual());return 0;
 }catch(Exception ex){if(!args.Contains("--test"))MessageBox.Show(ex.Message);return 1;}
 }
}
