# JoyWeave

เสียบ GameSir X5 Lite เข้ากับมือถือ Android แล้วใช้เล่นเกมบน Windows ผ่าน Wi-Fi ได้เลย เกมจะเห็นเป็นจอย Xbox 360 ถ้าไม่มีจอยก็ใช้ปุ่มบนหน้าจอแทนได้

[ดาวน์โหลด JoyWeave สำหรับ Android และ Windows](https://github.com/BANKOZAKA1/JoyWeave/releases/latest)

## ต่อจอยครั้งแรก

1. บนคอม ติดตั้ง [ViGEmBus](https://github.com/nefarius/ViGEmBus/releases) แล้วเปิด `JoyWeave-Server-win-x64.exe` ทิ้งไว้
2. บนมือถือ ติดตั้ง `JoyWeave-Android.apk` แล้วต่อ Wi-Fi วงเดียวกับคอม
3. เสียบ X5 Lite ในโหมด Android (ไฟสีน้ำเงินเข้ม) เปิด JoyWeave แล้วแตะชื่อคอม
4. ลองกด A ถ้าอยากเช็กว่าคอมรับปุ่มได้หรือยัง ให้เปิด **Developer mode** ในหน้าต่างเซิร์ฟเวอร์

ถ้าแอปหาคอมไม่เจอ ลองกรอก IP ที่แสดงบนเซิร์ฟเวอร์โดยตรง ใช้เฉพาะเครือข่ายที่ไว้ใจได้ เพราะเซิร์ฟเวอร์รับคำสั่งโดยไม่ต้องใส่รหัสผ่าน

## ใช้ไจโร

แตะ **Gyro Off** ที่ด้านบนของหน้าจอจอยเพื่อสลับโหมด

- **Steer** ถือมือถือในท่าที่ถนัด กด **Center** แล้วหมุนซ้ายขวาเหมือนพวงมาลัย
- **Aim** ขยับมือถือเพื่อเล็ง ใช้ร่วมกับสติกขวาได้ แตะตัวเลขข้างชื่อโหมดเพื่อปรับความไว

## เล่นสองคนด้วยคีย์บอร์ด

ใช้ `JoyWeave-DualKeys-win-x64.zip` ไฟล์เดียว ไม่ต้องเปิดเซิร์ฟเวอร์หรือใช้มือถือ ต้องมี ViGEmBus และ .NET Desktop Runtime 9 x64 บนคอม

แตก ZIP ทั้งโฟลเดอร์ เปิด `DualKeys.exe` แล้วกด F1 บนคีย์บอร์ดตัวแรก ตามด้วย F1 บนตัวที่สอง ถ้าจับคู่ผิดให้กด F12 แล้วเริ่มใหม่

เกมยังรับปุ่มคีย์บอร์ดเดิมได้ ถ้ากดครั้งเดียวแล้วออกสองคำสั่ง ให้เลือกใช้จอยทั้งสองคนในเมนูเกม

[วิธีวัดความหน่วงของปุ่ม A และไจโร](https://github.com/BANKOZAKA1/JoyWeave/tree/latency-test#readme)

<details>
<summary>บิลด์จากซอร์สบน Windows</summary>

ใช้ Android SDK 37 สำหรับแอปมือถือ, .NET 10 SDK สำหรับเซิร์ฟเวอร์ และ .NET 9 SDK สำหรับ DualKeys เปิด PowerShell ที่โฟลเดอร์หลักของโปรเจกต์ แล้วเลือกใช้คำสั่งตามส่วนที่ต้องการ

~~~powershell
cd androidapp3
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
cd ..
dotnet publish server/DroidOSS.App -c Release -r win-x64 --self-contained -p:PublishSingleFile=true -p:IncludeNativeLibrariesForSelfExtract=true -o dist/Server
dotnet publish DualKeys/DualKeys.csproj -c Release -o dist/DualKeys
~~~

ไฟล์ APK อยู่ใน `androidapp3/app/build/outputs/apk/debug/` ถ้าบิลด์ด้วยกุญแจคนละตัวกับรุ่นที่ติดตั้งไว้ Android จะไม่ยอมให้ติดตั้งทับ

</details>

พัฒนาต่อจาก [droidOSS v0.2.0](https://github.com/kakashi812/droidOSS/tree/v0.2.0) ของ kakashi812 ภายใต้ [GPL-3.0](LICENSE) ดู [คู่มือต้นฉบับและเครดิต](UPSTREAM.md) หรือ [รายละเอียดโปรโตคอล](docs/PROTOCOL.md)
