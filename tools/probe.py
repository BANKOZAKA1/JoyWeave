import sys
if len(sys.argv)!=2: raise SystemExit("Usage: python tools/probe.py PC_LAN_IP")
import ctypes as c,socket,time,struct,collections,statistics,pathlib
clock=time.perf_counter_ns
sock=socket.socket(socket.AF_INET,socket.SOCK_DGRAM)
sock.bind((sys.argv[1],48739))
sock.setblocking(False)
get=c.WinDLL("xinput1_4").XInputGetState
state=c.create_string_buffer(16)
last={}
edges=[]
events=[]
sync=[]
peer=None
start=clock()
report=pathlib.Path(__file__).parent/'probe-status.txt'
c.windll.winmm.timeBeginPeriod(1)
tick=start
while clock()-start<1800*10**9:
 for i in range(4):
  if get(i,state):last.pop(i,None);continue
  t=clock()
  seq,buttons,l,r,x,y,u,v=struct.unpack('<IHBBhhhh',state.raw)
  cur=(bool(buttons&4096),max(abs(u),abs(v))>=9000)
  old=last.get(i,cur)
  for j,k in enumerate('AG'):
   if cur[j] and not old[j]:edges.append((k,t,i))
  last[i]=cur
 try:
  data,addr=sock.recvfrom(128)
  b=clock()
  f=data.decode('ascii').split()
  if peer and addr!=peer:continue
  if f[0]=='P' and len(f)==2:
   a=int(f[1])
   sock.sendto(f'R {a} {b} {clock()}'.encode(),addr)
  elif f[0]=='S' and len(f)==5:
   a,b1,c1,d=map(int,f[1:])
   rt=(d-a)-(c1-b1)
   if 0<rt<200000000 and 0<=b-c1<500000000:
    peer=addr
    sync.append((a,rt,((b1-a)+(c1-d))//2))
  elif f[0] in ('A','G') and addr==peer:events.append((f[0],int(f[1])))
 except (OSError,ValueError,IndexError):pass
 if clock()>=tick:
  tick=clock()+1000000000
  used=set()
  lines=[f'connected={peer} sync={len(sync)} slots={list(last)} windows_edges={len(edges)} android_events={len(events)}']
  for kind in 'AG':
   delays=[];errors=[]
   for k,t0 in events:
    if k!=kind:continue
    near=[v for v in sync if abs(v[0]-t0)<4000000000]
    if not near:continue
    _,rt,off=min(near,key=lambda v:v[1])
    for idx,(tag,t,i) in enumerate(edges):
     dt=(t-t0-off)/1e6
     if tag==k and idx not in used and -2<=dt<200:
      used.add(idx);delays.append(round(dt,2));errors.append(round(rt/2e6,2));break
   lines.append(f'{kind} matched={len(delays)} windows={sum(q[0]==kind for q in edges)} android={sum(q[0]==kind for q in events)}')
   if delays:lines.append(f'median={statistics.median(delays)} ms maxHalfRTT={max(errors)} ms values={delays[-40:]}')
  report.write_text(chr(10).join(lines))
 time.sleep(.001)
c.windll.winmm.timeEndPeriod(1)

