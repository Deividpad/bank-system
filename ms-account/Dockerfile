FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/ms-account.jar app.jar
EXPOSE 8095
ENTRYPOINT ["java","-jar","app.jar"]