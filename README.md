# JoyWeave Test

Build the Android app on this branch using the commands below. Run the standard server and connect one pad only. On Windows run **python tools/probe.py PC_LAN_IP**, replacing PC_LAN_IP with the PC Wi-Fi IPv4 address. Use a trusted network. The receiver listens on UDP 48739 for 30 minutes.

Open JoyWeave Test, connect and wait 3 seconds. Press A ten times at one-second intervals. Switch to Aim, leave the right stick untouched and rotate the phone in short bursts with pauses. Read **tools/probe-status.txt**. A and G report estimated delays from Android event timestamps to matching XInput changes. Matching is approximate and excludes physical button travel, controller firmware and display latency. Check sample counts and clock uncertainty.

# JoyWeave • GameSir X5 Lite + Gyro

Personal modifications to [kakashi812/droidOSS v0.2.0](https://github.com/kakashi812/droidOSS/tree/v0.2.0), under the original GPL-3.0 license.

[Download JoyWeave](https://github.com/BANKOZAKA1/JoyWeave/releases/latest) · [Latency Test](https://github.com/BANKOZAKA1/JoyWeave/releases/tag/v0.3.0-test.1)

## วิธีใช้รุ่นนี้

- **main** ใช้ GameSir X5 Lite โหมด Android เสียบมือถือ เปิดแอปแล้วเลือก PC ที่รันเซิร์ฟเวอร์ใน LAN ส่วนตัวเดียวกัน ปุ่มสัมผัสและจอยส่งรวมกันที่ 125 Hz แตะ Gyro Off เพื่อเลือก Steer หรือ Aim
- **DualKeys** ใช้คีย์บอร์ดสองตัวบน Windows โดยตรง กด F1 บนแต่ละตัวแล้วใช้ F12 เพื่อรีเซ็ต ต้องมี ViGEmBus และ .NET Desktop Runtime 9
- **[latency-test](https://github.com/BANKOZAKA1/JoyWeave/tree/latency-test)** เป็นแอปทดสอบแยกสำหรับจับเวลาปุ่ม A และ Gyro ร่วมกับตัวอ่าน XInput บน Windows

### Build on Windows

With Android SDK 37 and the Gradle wrapper, run the following from the repository root. DualKeys requires the .NET 9 SDK. Use .NET 10 SDK for the Windows server.

~~~powershell
cd androidapp3
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
cd ..
dotnet publish server/DroidOSS.App -c Release -r win-x64 --self-contained -p:PublishSingleFile=true -p:IncludeNativeLibrariesForSelfExtract=true -o dist/Server
dotnet publish DualKeys/DualKeys.csproj -c Release -o dist/DualKeys
~~~

The debug APK is in **androidapp3/app/build/outputs/apk/debug/**. Signing keys are local to the build machine. Use a trusted LAN because the UDP protocol has no authentication.

## Windows setup

Install [ViGEmBus](https://github.com/nefarius/ViGEmBus/releases) and run JoyWeave-Server-win-x64.exe. On the same trusted LAN, select the PC in JoyWeave. The server listens on UDP 27500 and discovery uses UDP 27501. Open Developer mode to check controller input.

See the [protocol](docs/PROTOCOL.md) and [upstream documentation](https://github.com/kakashi812/droidOSS/tree/v0.2.0) for details about the original project.
[Original guide and acknowledgements](UPSTREAM.md)
