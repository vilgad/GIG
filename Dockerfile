# ---------- build stage ----------
FROM eclipse-temurin:25-jdk-jammy AS build
WORKDIR /app

# Pehle sirf pom: dependencies ki layer cache ho jaati hai
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src ./src
# Tests CI mein chalte hain (Testcontainers ko Docker chahiye, jo image build ke andar nahi hota)
RUN ./mvnw -B -q package -DskipTests

# ---------- runtime stage ----------
FROM eclipse-temurin:25-jre-jammy
WORKDIR /app

# Root ki jagah normal user
RUN groupadd --system app && useradd --system --gid app --no-create-home app

COPY --from=build /app/target/*.jar app.jar
USER app

# Default production; local dev ke liye compose / .env se override ho sakta hai
ENV SPRING_PROFILES_ACTIVE=prod

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]
