# End-to-End DevOps CI/CD Pipeline Project

## Project Overview
This project demonstrates an end-to-end DevOps CI/CD pipeline to automate application build, code quality analysis, artifact publishing, Docker image creation, Kubernetes deployment, and application monitoring.
## Project Architecture

![DevOps CI/CD Pipeline Architecture](<End-to-End DevOps CI_CD Pipeline Architecture.png>)

## Technologies Used
- **Cloud Platform:** AWS EC2
- **Version Control:** Git, GitHub
- **CI/CD:** Jenkins
- **Code Quality:** SonarQube
- **Artifact Repository:** Nexus Repository
- **Containerization:** Docker
- **Orchestration:** Kubernetes, Minikube
- **Monitoring:** Prometheus, Grafana
- **Build Tool:** Maven
- **Programming Language:** Java

## CI/CD Pipeline Workflow
1. Developer pushes code to GitHub.
2. Jenkins detects changes using Poll SCM.
3. Application is checked out from GitHub.
4. Maven builds the application and executes unit tests.
5. SonarQube performs code quality analysis.
6. Nexus stores the generated Maven artifact.
7. Docker builds and pushes the application image.
8. Kubernetes deploys the application.
9. Smoke tests verify application availability.

## Monitoring
- Prometheus collects application metrics.
- Grafana visualizes application performance.
- Application health and metrics are monitored through dashboards.

## Key Features
- Automated CI/CD pipeline.
- Automated unit testing.
- Code quality analysis.
- Docker image creation and publishing.
- Kubernetes deployment and rollback.
- Application monitoring and visualization.
- Pipeline failure handling for broken unit tests.

## Project Outcome
Successfully implemented an end-to-end DevOps pipeline integrating source control, CI/CD automation, code quality, artifact management, containerization, Kubernetes deployment, and monitoring.

## Repository
GitHub: https://github.com/Abinaya93852/devops-demo
