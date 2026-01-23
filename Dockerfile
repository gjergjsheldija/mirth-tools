FROM maven:3.9.4-eclipse-temurin-17 AS build

WORKDIR /app
COPY source/hl7v2testing/pom.xml .

RUN mvn dependency:go-offline -B
COPY source/hl7v2testing/src ./src

RUN mvn package -DskipTests

FROM eclipse-temurin:17-jre-alpine AS runner

WORKDIR /app

COPY --from=build /app/target/hl7v2testing-0.0.1.jar /app/hl7v2testing-0.0.1.jar
COPY --from=build /app/target/lib /app/lib

RUN mkdir /results

CMD ["java", "-cp", "hl7v2testing-0.0.1.jar:lib/*", "com.gjergjsheldija.hl7v2testing.Hl7Testing"]