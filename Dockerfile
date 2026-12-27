FROM amazoncorretto:25
WORKDIR /app
COPY dashboard.jar .
ENTRYPOINT ["java", "-jar", "dashboard.jar"]
