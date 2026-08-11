pipeline {
    agent any

    environment {
        // DockerHub Credentials
        // Create these credentials in Jenkins: Manage Jenkins -> Credentials -> Global -> Add Credentials (Username with password)
        DOCKERHUB_CREDENTIALS_ID = 'dockerhub-credentials' // Jenkins credential ID for DockerHub
        DOCKER_USERNAME = 'arpankumarpanja' // Replace with your actual DockerHub username

        // AWS EC2 Details
        // Create SSH credentials in Jenkins for your EC2 PEM key
        EC2_USER = 'ubuntu'
        EC2_IP = '13.48.123.143' // Replace with your EC2 Public IP
        SSH_CREDENTIAL_ID = 'aws-ec2-key' // Jenkins credential ID for your EC2 PEM key
        APP_DIR = '/home/ubuntu/mcq-microservices'
        
        // GitHub Details
        GIT_REPO_URL = 'https://github.com/arpankumarpanja/MCQ-SpringBoot-Microservice.git'
        GIT_BRANCH = 'deploy'
        // If your repo is private, add a Jenkins credential for GitHub (Personal Access Token)
        GITHUB_CREDENTIALS_ID = 'github-access-token' 
        
        EMAIL = 'panjakras@gmail.com'
    }

    stages {
        stage('Checkout Code') {
            steps {
                // Jenkins pulls the code from GitHub to its local workspace
                // dir('mcq-build') {
                git branch: "${GIT_BRANCH}", 
                    credentialsId: "${GITHUB_CREDENTIALS_ID}", 
                    url: "${GIT_REPO_URL}"
                // }
            }
        }

        stage('Build Docker Images') {
            steps {
                script {
                    echo "Building Docker images for all microservices..."
                    // We build each microservice image locally on the Jenkins server
                    sh "docker build -t ${DOCKER_USERNAME}/config-server:latest -f config-server/Dockerfile ."
                    sh "docker build -t ${DOCKER_USERNAME}/eureka-server:latest -f eureka-server/Dockerfile ."
                    sh "docker build -t ${DOCKER_USERNAME}/api-gateway:latest -f api-gateway/Dockerfile ."
                    sh "docker build -t ${DOCKER_USERNAME}/auth-service:latest -f auth-service/Dockerfile ."
                    sh "docker build -t ${DOCKER_USERNAME}/exam-service:latest -f exam-service/Dockerfile ."
                    sh "docker build -t ${DOCKER_USERNAME}/execution-service:latest -f execution-service/Dockerfile ."
                    // PHP / Adminer
                    sh "test -f php/Dockerfile"
                    sh "test -f php/adminer.php"
                    sh "test -f php/index.php"
                    sh "docker build -t ${DOCKER_USERNAME}/php_adminer:latest -f php/Dockerfile ."
                }
            }
        }

        stage('Push to DockerHub') {
            steps {
                script {
                    echo "Logging into DockerHub and pushing images..."
                    withCredentials([usernamePassword(credentialsId: DOCKERHUB_CREDENTIALS_ID, usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                        // Login to DockerHub
                        sh "echo \$DOCKER_PASS | docker login -u \$DOCKER_USER --password-stdin"
                        
                        // Push images
                        sh "docker push ${DOCKER_USERNAME}/config-server:latest"
                        sh "docker push ${DOCKER_USERNAME}/eureka-server:latest"
                        sh "docker push ${DOCKER_USERNAME}/api-gateway:latest"
                        sh "docker push ${DOCKER_USERNAME}/auth-service:latest"
                        sh "docker push ${DOCKER_USERNAME}/exam-service:latest"
                        sh "docker push ${DOCKER_USERNAME}/execution-service:latest"
                        sh "docker push ${DOCKER_USERNAME}/php_adminer:latest"
                    }
                }
            }
        }

        stage('Deploy to EC2') {
            steps {
                sshagent(credentials: [SSH_CREDENTIAL_ID]) {
                    // 1. Create deployment directory on EC2
                    sh "ssh -o StrictHostKeyChecking=no ${EC2_USER}@${EC2_IP} 'mkdir -p ${APP_DIR}'"
                    
                    // 2. Copy the production docker-compose file from Jenkins workspace to EC2
                    sh "scp -o StrictHostKeyChecking=no docker-compose.prod.yml ${EC2_USER}@${EC2_IP}:${APP_DIR}/docker-compose.yml"
                    
                    // 3. SSH into EC2, pull latest images from DockerHub, and start containers
                    sh """
                    ssh -o StrictHostKeyChecking=no ${EC2_USER}@${EC2_IP} '
                        cd ${APP_DIR}
                        # Export the username so docker-compose.yml can resolve \${DOCKER_USERNAME}
                        export DOCKER_USERNAME=${DOCKER_USERNAME}
                        
                        # Stop existing containers
                        docker compose down
                        
                        # Pull latest images from DockerHub
                        docker compose pull
                        
                        # Start all containers in the background
                        docker compose up -d
                        
                        # Clean up old unused images to free up space
                        docker image prune -f
                    '
                    """
                }
            }
        }
        
        stage('Send Email Notification') {
            steps {
               emailext(
                subject: "MCQ Microservices Deployed Successfully!",
                body: "Your app is live! API Gateway: http://${EC2_IP}:8080 | Eureka: http://${EC2_IP}:8761 | Adminer: http://${EC2_IP}:8079 Portanier: http://${EC2_IP}:9443",
                to: "${EMAIL}"
               )
            }
        }
    }
    
    post {
        always {
            // Clean up local workspace and docker images on Jenkins to save disk space
            cleanWs()
            sh "docker logout || true"
            sh "docker system prune -af --volumes || true"
        }
    }
}