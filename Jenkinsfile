
pipeline {
    agent any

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
