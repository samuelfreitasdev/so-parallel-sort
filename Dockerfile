# syntax=docker/dockerfile:1

FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
# The wrapper and build files first, so the downloads are reused while only the code changes
COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle gradle
RUN ./gradlew --no-daemon -q dependencies
COPY src src
RUN ./gradlew --no-daemon -q installDist

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
COPY --from=build /src/build/install/so-trab-01/lib lib
COPY docs/images docs/images
USER app
# Inside the container the server must accept the forwarded port; compose publishes it only to this computer
ENV DEMO_HOST=0.0.0.0
EXPOSE 8765
CMD ["java", "-cp", "lib/*", "br.com.sf.so.trab01.demo.DemoServerKt"]
