pipeline {
    agent any

    tools {
        maven 'Maven'
        jdk 'jdk-25'
    }

    stages {
        stage('build jar') {
            steps {
                sh 'mvn package'
            }
        }

        stage('build image') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'docker-hub-repo',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )
                ]) {
                    sh '''
                        set -eu
                        IMAGE="somto93/docker-repo:2.0"

                        docker build -t "$IMAGE" .

                        printf '%s' "$DOCKER_PASS" | \
                            docker login --username "$DOCKER_USER" --password-stdin

                        docker push "$IMAGE"
                    '''
                }
            }
        }

        stage('deploy') {
            steps {
                echo 'Deploying application... (placeholder only)'
            }
        }
    }
}
