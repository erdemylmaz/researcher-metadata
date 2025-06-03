FROM openjdk:17-jdk-slim

WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

COPY src ./src

RUN ./mvnw clean install -DskipTests

EXPOSE 8085

CMD bash -c "mkdir uploads && \
        mkdir uploads/files && \
        mkdir uploads/files/test && \
        touch uploads/files/test/resume.txt && \
        touch uploads/files/test/hr_specialist001_resume.txt && \
        touch uploads/files/test/job_applicant001_resume.txt && \
        echo 'resume' > uploads/files/test/resume.txt && \
        echo 'hr specialist 001 resume' > uploads/files/test/hr_specialist001_resume.txt && \
        echo 'job applicant 001 resume' > uploads/files/test/job_applicant001_resume.txt && \
        python3 ~/external-api/app.py && \
        java -jar target/researcher-metadata-0.0.1-SNAPSHOT.jar"