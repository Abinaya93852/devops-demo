pipeline {
    agent any

    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 30, unit: 'MINUTES')
    }

    environment {
        APP_NAME = 'devops-demo'
        K8S_NS    = 'devops-demo'
        SONAR_VER = '4.0.0.4121'
        REGISTRY = "${env.NEXUS_REGISTRY}"
        IMAGE     = "${env.NEXUS_REGISTRY}/devops-demo:${env.BUILD_NUMBER}"
    }

    stages {

        stage('Preflight') {
            steps {
                sh '''
                    echo "Registry: ${NEXUS_REGISTRY:?NEXUS_REGISTRY is not set in Jenkins global properties}"
                    git log -1 --oneline
                    java -version
                    mvn -version
                    docker version --format '{{.Client.Version}}'
                    kubectl version --client
                    kubectl get nodes
                '''
            }
        }

        stage('Build and Unit Test') {
            steps {
                sh 'mvn -B -ntp clean verify'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh '''
                        mvn -B -ntp org.sonarsource.scanner.maven:sonar-maven-plugin:${SONAR_VER}:sonar \
                          -Dsonar.projectKey=devops-demo -Dsonar.projectName=devops-demo \
                          -Dsonar.host.url=${SONAR_HOST_URL} -Dsonar.token=${SONAR_AUTH_TOKEN}
                    '''
                }
            }
        }

        stage('Quality Gate') {
            options {
                timeout(time: 5, unit: 'MINUTES')
            }
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh '''
                        set -e
                        AUTH="$SONAR_AUTH_TOKEN:"
                        CE_URL=$(grep "^ceTaskUrl=" target/sonar/report-task.txt | cut -d= -f2-)
                        echo "Sonar CE task: $CE_URL"
                        STATUS=""
                        for i in $(seq 1 60); do
                             STATUS=$(curl -s -u "$AUTH" "$CE_URL" | jq -r ".task.status")
                             echo "Background task status: $STATUS"
                             if [ "$STATUS" = "SUCCESS" ]; then break; fi
                             if [ "$STATUS" = "FAILED" ] || [ "$STATUS" = "CANCELED" ]; then
                                 echo "SonarQube background task failed"
                                 exit 1
                             fi
                             sleep 5
                        done
                        if [ "$STATUS" != "SUCCESS" ]; then
                            echo "Timed out waiting for SonarQube"
                            exit 1
                        fi
                        ANALYSIS_ID=$(curl -s -u "$AUTH" "$CE_URL" | jq -r ".task.analysisId")
                        API="$SONAR_HOST_URL/api/qualitygates/project_status"
                        QG=$(curl -s -u "$AUTH" "$API?analysisId=$ANALYSIS_ID" | jq -r ".projectStatus.status")
                        echo "Quality Gate status: $QG"
                        if [ "$QG" != "OK" ]; then
                            echo "Quality Gate FAILED - open the SonarQube dashboard for details"
                            exit 1
                        fi
                    '''
                }
            }
        }

        stage('Publish JAR to Nexus') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'nexus-creds',
                                                  usernameVariable: 'NEXUS_USER',
                                                  passwordVariable: 'NEXUS_PASS')]) {
                    sh 'mvn -B -ntp clean deploy -DskipTests'
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t ${IMAGE} -t ${REGISTRY}/${APP_NAME}:latest .'
            }
        }

        stage('Docker Push to Nexus') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'nexus-creds',
                                                  usernameVariable: 'NEXUS_USER',
                                                  passwordVariable: 'NEXUS_PASS')]) {
                    sh '''
                        echo "$NEXUS_PASS" | docker login ${REGISTRY} -u "$NEXUS_USER" --password-stdin
                        docker push ${IMAGE}
                        docker push ${REGISTRY}/${APP_NAME}:latest
                        docker logout ${REGISTRY}
                    '''
                }
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                sh '''
                    sed "s|IMAGE_PLACEHOLDER|${IMAGE}|g" k8s/deployment.yaml | kubectl apply -f -
                    kubectl apply -f k8s/service.yaml
                    kubectl apply -f k8s/servicemonitor.yaml
                    kubectl -n ${K8S_NS} rollout status deployment/${APP_NAME} --timeout=240s
                    kubectl -n ${K8S_NS} get pods,svc -o wide
                '''
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    NODE_IP=$(kubectl get nodes -o jsonpath='{.items[0].status.addresses[0].address}')
                    echo "Testing http://$NODE_IP:30080"
                    for i in $(seq 1 20); do
                        if curl -sf "http://$NODE_IP:30080/actuator/health" | grep -q UP; then
                            echo "Smoke test passed"
                            curl -s "http://$NODE_IP:30080/api/greet?name=Jenkins"
                            exit 0
                        fi
                        sleep 3
                    done
                    echo "Smoke test FAILED"
                    exit 1
                '''
            }
        }
    }

    post {
        always {
            sh 'docker image prune -f || true'
        }
        success {
            echo "SUCCESS: ${env.IMAGE} is live on Kubernetes"
        }
        failure {
            echo 'FAILED: open the red stage and read its log'
        }
    }
}
