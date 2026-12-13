
pipeline {
    agent any
    
    environment {
    PATH+DOCKER = '/usr/local/bin:/Applications/Docker.app/Contents/Resources/bin'
    DOCKER_REPO = 'sujan0705/simple-calculator'
}

    tools {
        jdk 'JDK-25'
        maven 'Maven-3.10.3'
    }

    stages {

        stage('SCM Synchronization') {
            steps {
                echo 'Fetching source code from GitHub...'
                checkout scm
            }
        }

        stage('Static Verification') {
            steps {
                echo 'Validating Maven project...'
                sh 'mvn validate'
            }
        }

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

        
		stage('SonarQube Analysis') {
		    steps {
		        echo 'Starting SonarQube analysis...'
		
		        withSonarQubeEnv('SonarQube-Local') {
		            sh 'mvn sonar:sonar'
		        }
		    }
		}
		
		stage('Quality Gate') {
		    steps {
		        echo 'Waiting for SonarQube Quality Gate result...'
		
		        timeout(time: 10, unit: 'MINUTES') {
		            waitForQualityGate abortPipeline: true
		        }
		    }
		}
		
		stage('Docker Image Build') {
    steps {
        echo 'Building Docker Image...'
        sh 'docker build -t "$DOCKER_REPO:$BUILD_NUMBER" .'
    			}
			}
			
		stage('Verify Docker Access') {
    steps {
        echo 'Checking Docker CLI access from Jenkins...'
        sh 'which docker'
        sh 'docker --version'
        sh 'docker info'
    }
}
		stage('Docker Image Tag') {
    steps {
        echo 'Tagging Docker Image...'
        sh 'docker tag "$DOCKER_REPO:$BUILD_NUMBER" "$DOCKER_REPO:latest"'
    }
}

stage('Push to Docker Hub') {
    steps {
        withCredentials([
            usernamePassword(
                credentialsId: 'dockerhub-credentials',
                usernameVariable: 'DOCKER_USERNAME',
                passwordVariable: 'DOCKER_PASSWORD'
            )
        ]) {
            sh '''
                set -eu
                set +x

                echo "$DOCKER_PASSWORD" | docker login \
                    --username "$DOCKER_USERNAME" \
                    --password-stdin

                docker push "$DOCKER_REPO:$BUILD_NUMBER"

                docker push "$DOCKER_REPO:latest"

                docker logout
            '''
        }
    }
}

    }

    post {
        success {
            echo 'Build and SonarQube analysis completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check Console Output.'
        }
    }
}
