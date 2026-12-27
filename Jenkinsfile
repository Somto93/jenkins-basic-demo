def gv

pipeline {
    agent any

    tools {
        maven 'Maven'
        jdk 'JDK-25'
    }

    stages {
        stage('Increment Version') {
            steps {
                echo 'Incrementing application version...'
                sh '''
                    mvn build-helper:parse-version versions:set \
                      -DnewVersion='${parsedVersion.majorVersion}.${parsedVersion.minorVersion}.${parsedVersion.nextIncrementalVersion}' \
                      versions:commit
                '''
            }
        }
        stage('init') {
            steps {
                script {
                    gv = load 'script.groovy'
                }
            }
        }

        stage('build jar') {
            steps {
                script {
                    gv.buildJar()
                }
            }
        }

        stage('Build and Push Image') {
            steps {
                script {
                    def imageName = 'somto93/docker-repo:4.0'
                    buildImage(imageName)
                    dockerLogin()
                    dockerPush(imageName)
                }
            }
        }

        stage('deploy') {
            steps {
                script {
                    gv.deployApp()
                }
                sh "echo complete"
                sh "echo everything is now set"
            }
        }
    }
}
