pipeline {
    agent any

    tools {
        maven 'Maven'
        jdk 'JDK-25'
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
                        credentialsId: '7ddf2242-59e1-4d58-a19d-49417859b0f2',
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
