# Sử dụng hình ảnh Maven để build ứng dụng
FROM maven:3.8.5-openjdk-17 AS build

# Đặt thư mục làm việc cho quá trình build
WORKDIR /build

# Sao chép file cấu hình Maven và mã nguồn vào container
COPY pom.xml .
COPY src ./src

# Build ứng dụng và tạo file JAR
RUN mvn clean package -DskipTests

# Sử dụng hình ảnh Java 17 để chạy ứng dụng
FROM openjdk:17-jdk-slim

# Đặt thư mục làm việc trong container
WORKDIR /app

# Sao chép file JAR từ giai đoạn build vào container
COPY --from=build /build/target/*.jar app.jar

# Mở cổng 8080 để ứng dụng có thể truy cập
EXPOSE 8080

# Lệnh để chạy ứng dụng
ENTRYPOINT ["java", "-jar", "app.jar"]
