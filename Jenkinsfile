def gv

pipeline {   
    agent any
    tools {
        maven 'Maven'
    }
    stages {
        stage("init") {
            steps {
                script {
                    gv = load "script.groovy"
                }
            }
        }
        
       
        
        stage('build jar') {
            steps {
                script {
                    def jdk25 = tool name: 'jdk-25',
                                     type: 'hudson.model.JDK'
        
                    withEnv([
                        "JAVA_HOME=${jdk25}",
                        "PATH+JDK=${jdk25}/bin"
                    ]) {
                        sh '''
                            echo "JAVA_HOME=$JAVA_HOME"
                            "$JAVA_HOME/bin/java" -version
                            "$JAVA_HOME/bin/javac" -version
                            mvn -version
                        '''
        
                        gv.buildJar()
                    }
                }
            }
        }

        stage("build image") {
            steps {
                script {
                    gv.buildImage()
                }
            }
        }

        stage("deploy") {
            steps {
                script {
                    gv.deployApp()
                }
            }
        }               
    }
} 
