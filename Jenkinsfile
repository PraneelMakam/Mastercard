pipeline {
    agent any
    
    environment {
        DOCKER_REGISTRY = 'your-registry.io'
        IMAGE_NAME = 'fraud-detection-service'
        KUBERNETES_NAMESPACE = 'fraud-detection'
    }
    
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        
        stage('Build') {
            steps {
                sh 'mvn clean compile -DskipTests'
            }
        }
        
        stage('Test') {
            steps {
                sh 'mvn test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                    jacoco execPattern: 'target/jacoco.exec'
                }
            }
        }
        
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn sonar:sonar'
                }
            }
        }
        
        stage('Build Docker Image') {
            steps {
                script {
                    def imageTag = "${DOCKER_REGISTRY}/${IMAGE_NAME}:${BUILD_NUMBER}"
                    sh """
                        docker build -t ${imageTag} .
                        docker tag ${imageTag} ${DOCKER_REGISTRY}/${IMAGE_NAME}:latest
                        docker push ${imageTag}
                        docker push ${DOCKER_REGISTRY}/${IMAGE_NAME}:latest
                    """
                }
            }
        }
        
        stage('Deploy to EKS') {
            steps {
                script {
                    sh """
                        kubectl set image deployment/fraud-detection-service \
                            fraud-detection-service=${DOCKER_REGISTRY}/${IMAGE_NAME}:${BUILD_NUMBER} \
                            -n ${KUBERNETES_NAMESPACE}
                        kubectl rollout status deployment/fraud-detection-service -n ${KUBERNETES_NAMESPACE}
                    """
                }
            }
        }
    }
    
    post {
        success {
            echo 'Pipeline succeeded!'
        }
        failure {
            emailext subject: "Build Failed: ${env.JOB_NAME}",
                     body: "Build ${env.BUILD_NUMBER} failed. Check console output for details.",
                     to: "team@mastercard.com"
        }
        always {
            cleanWs()
        }
    }
}

