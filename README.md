# SimpleESP (Fabric 1.21.11, client-side)

Right Shift mở menu (đổi trong Options > Controls > SimpleESP).
Config: .minecraft/config/simpleesp.json

## Build
Yêu cầu: JDK 21.
1. Tạo template tại https://fabricmc.net/develop/template/ (1.21.11, Mojang mappings)
   hoặc dùng Gradle wrapper của một project Fabric 1.21.11 bất kỳ.
2. Chép thư mục `gradle/`, `gradlew`, `gradlew.bat` của template vào project này
   (hoặc chạy `gradle wrapper` nếu đã cài Gradle phiên bản mà Loom 1.14 yêu cầu).
3. Chạy:   ./gradlew build        (Windows: gradlew.bat build)
4. Jar nằm ở build/libs/SimpleESP-1.0.0.jar  (không lấy file *-sources.jar)
5. Bỏ jar vào thư mục mods cùng Fabric API.
