# JoyWeave Test

ใช้วัดว่า Android รับปุ่ม A หรืออ่านค่าไจโรแล้ว อีกกี่มิลลิวินาที Windows ถึงเห็นการเปลี่ยนแปลงผ่าน XInput

ถ้าต้องการเล่นเกมอย่างเดียว ให้ใช้ [JoyWeave รุ่นปกติ](https://github.com/BANKOZAKA1/JoyWeave#readme)

## เริ่มจับเวลา

1. เปิด [JoyWeave Server](https://github.com/BANKOZAKA1/JoyWeave/releases/latest) บน Windows แล้วจด IPv4 ที่แสดงในหน้าต่างเซิร์ฟเวอร์
2. จาก [รุ่นทดสอบ](https://github.com/BANKOZAKA1/JoyWeave/releases/tag/v0.3.0-test.1) ติดตั้ง `JoyWeave-Test.apk` บนมือถือ และดาวน์โหลด `probe.py` ลงคอม
3. เปิด PowerShell ในโฟลเดอร์ที่เก็บ `probe.py` แล้วรันคำสั่งด้านล่าง เปลี่ยน IP ตัวอย่างเป็น IPv4 ของคอม ต้องติดตั้ง Python 3 ก่อน

```powershell
python probe.py 192.168.1.20
```

ปิดแอป JoyWeave รุ่นปกติ เปิด **JoyWeave Test** แล้วเลือกคอมในเครือข่ายเดียวกัน ใช้จอยแค่ตัวเดียวระหว่างทดสอบ รอ 3 วินาทีให้มือถือกับคอมเทียบเวลากัน

- **ปุ่ม A** กดบนจอย 10 ครั้ง ห่างกันครั้งละประมาณ 1 วินาที
- **ไจโร** เปิด Aim ปล่อยสติกขวาไว้ตรงกลาง หมุนมือถือเร็ว ๆ สั้น ๆ แล้วหยุดนิ่ง ทำซ้ำ 10 ครั้ง

## อ่านผล

เปิด `probe-status.txt` ข้างไฟล์ `probe.py` สคริปต์จะอัปเดตผลทุกวินาทีและหยุดเองหลัง 30 นาที ใช้ UDP พอร์ต 48739 บนเครือข่ายส่วนตัวที่ไว้ใจได้

ดูบรรทัด `A` สำหรับปุ่มจอย และ `G` สำหรับไจโร ค่า `matched` บอกจำนวนครั้งที่จับคู่เหตุการณ์ได้ ส่วน `median` คือค่ามัธยฐานของเวลาที่วัดได้ หน่วยเป็นมิลลิวินาที

ผลนี้เป็นค่าประมาณ การเทียบเวลาผ่าน Wi-Fi มีความคลาดเคลื่อน และช่วงที่วัดยังไม่รวมเวลาภายในจอยหรือเวลาที่เกมใช้วาดภาพขึ้นจอ

ถ้ารันจากซอร์ส ใช้ `python tools/probe.py` ตามด้วย IPv4 ของคอม ผลจะอยู่ในโฟลเดอร์ `tools`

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
