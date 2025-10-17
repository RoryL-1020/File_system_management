pipeline {
    agent any
    
    triggers {
        githubPush()
        pollSCM('H/5 * * * *')
    }
    
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        
        stage('Build') {
            steps {
                script {
                    if (isUnix()) {
                        sh './gradlew clean build -x test'
                    } else {
                        bat 'gradlew.bat clean build -x test'
                    }
                }
            }
        }
        
        stage('Unit Tests') {
            steps {
                script {
                    if (isUnix()) {
                        sh './gradlew test'
                    } else {
                        bat 'gradlew.bat test'
                    }
                }
            }
            post {
                always {
                    junit '**/build/test-results/test/TEST-*.xml'
                }
            }
        }
        
        stage('Code Coverage') {
            steps {
                script {
                    if (isUnix()) {
                        sh './gradlew jacocoTestReport'
                    } else {
                        bat 'gradlew.bat jacocoTestReport'
                    }
                }
            }
            post {
                always {
                    jacoco(
                        execPattern: '**/build/jacoco/*.exec',
                        classPattern: '**/build/classes/java/main',
                        sourcePattern: '**/src/main/java',
                        exclusionPattern: '**/view/**,**/Main.class'
                    )
                }
            }
        }
        
        stage('Code Coverage Check') {
            steps {
                script {
                    if (isUnix()) {
                        sh './gradlew jacocoTestCoverageVerification'
                    } else {
                        bat 'gradlew.bat jacocoTestCoverageVerification'
                    }
                }
            }
        }
        
        stage('Package') {
            when {
                branch 'main'
            }
            steps {
                script {
                    if (isUnix()) {
                        sh './gradlew jar'
                    } else {
                        bat 'gradlew.bat jar'
                    }
                }
                archiveArtifacts artifacts: '**/build/libs/*.jar', fingerprint: true
            }
        }
    }
    
    post {
        success {
            echo 'Build successful!'
        }
        failure {
            echo 'Build failed!'
        }
        always {
            cleanWs()
        }
    }
}
