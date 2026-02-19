FROM eclipse-temurin:21-jre-jammy

RUN addgroup --system spring && adduser --system spring --ingroup spring

WORKDIR /deployments

COPY build/libs/*.jar app.jar

RUN chown -R spring:spring /deployments

USER spring:spring

EXPOSE 8080

ENTRYPOINT ["java","-jar","/deployments/app.jar"]