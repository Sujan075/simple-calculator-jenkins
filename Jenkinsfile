
pipeline {

    agent any

    environment {
        DOCKER_REPO = 'sujan0705/simple-calculator'
    }

    tools {
        jdk 'JDK-25'
        maven 'Maven-3.10.3'
    }

    stages {

        // STAGE 1: Checkout source code from GitHub
        stage('SCM Synchronization') {
            steps {
                echo 'Fetching source code from GitHub...'
                checkout scm
            }
        }

        // STAGE 2: Validate Maven project
        stage('Static Verification') {
            steps {
                echo 'Validating Maven project...'
                sh 'mvn validate'
            }
        }

        // STAGE 3: Compile and execute JUnit tests
        stage('Compilation & Automated Testing') {
            steps {
                echo 'Compiling and executing JUnit tests...'
                sh 'mvn clean package'
            }

            post {
                always {
                    echo 'Publishing JUnit test reports...'
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        // STAGE 4: SonarQube static code analysis
        stage('SonarQube Analysis') {
            steps {
                echo 'Starting SonarQube analysis...'

                withSonarQubeEnv('SonarQube-Local') {
                    sh 'mvn sonar:sonar'
                }
            }
        }

        // STAGE 5: Wait for SonarQube Quality Gate
        stage('Quality Gate') {
            steps {
                echo 'Waiting for SonarQube Quality Gate result...'

                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        // STAGE 6: Verify Docker access
        stage('Verify Docker Access') {
            steps {
                withEnv(["PATH+DOCKER=/usr/local/bin:/Applications/Docker.app/Contents/Resources/bin"]) {

                    echo 'Checking Docker CLI access from Jenkins...'

                    sh 'which docker'
                    sh 'docker --version'
                    sh 'docker info'
                }
            }
        }

        // STAGE 7: Build Docker image
        stage('Docker Image Build') {
            steps {
                withEnv(["PATH+DOCKER=/usr/local/bin:/Applications/Docker.app/Contents/Resources/bin"]) {

                    echo 'Building Docker Image...'

                    sh 'docker build -t "$DOCKER_REPO:$BUILD_NUMBER" .'
                }
            }
        }

        // STAGE 8: Tag Docker image
        stage('Docker Image Tag') {
            steps {
                withEnv(["PATH+DOCKER=/usr/local/bin:/Applications/Docker.app/Contents/Resources/bin"]) {

                    echo 'Tagging Docker Image...'

                    sh 'docker tag "$DOCKER_REPO:$BUILD_NUMBER" "$DOCKER_REPO:latest"'
                }
            }
        }

        // STAGE 9: Push Docker image to Docker Hub
        stage('Push to Docker Hub') {
            steps {

                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {

                    withEnv(["PATH+DOCKER=/usr/local/bin:/Applications/Docker.app/Contents/Resources/bin"]) {

                        sh '''
                            set +x
                            set -eu

                            echo "Logging in to Docker Hub..."

                            trap 'docker logout >/dev/null 2>&1 || true' EXIT

                            printf '%s' "$DOCKER_PASSWORD" | docker login \
                                --username "$DOCKER_USERNAME" \
                                --password-stdin

                            echo "Pushing build-number image..."

                            docker push "$DOCKER_REPO:$BUILD_NUMBER"

                            echo "Pushing latest image..."

                            docker push "$DOCKER_REPO:latest"

                            echo "Both images pushed successfully!"
                        '''
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'Complete DevOps CI/CD Pipeline executed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check Console Output for details.'
        }
    }
}
