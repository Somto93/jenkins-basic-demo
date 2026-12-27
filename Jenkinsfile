@Library('jenkins-shared-library@master') _

def gv

pipeline {
    agent any

    tools {
        maven 'Maven'
        jdk 'JDK-25'
    }

    stages {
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
