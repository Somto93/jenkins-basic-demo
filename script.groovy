def buildJar() {
    echo 'Building Java application...'
    sh 'mvn clean package'
}

def buildImage() {
    echo 'Building and pushing Docker image...'

    withCredentials([
        usernamePassword(
            credentialsId: '7ddf2242-59e1-4d58-a19d-49417859b0f2',
            usernameVariable: 'DOCKER_USER',
            passwordVariable: 'DOCKER_PASS'
        )
    ]) {
        sh '''
            set -eu
            IMAGE="somto93/docker-repo:2.3"

            docker build -t "$IMAGE" .

            printf '%s' "$DOCKER_PASS" | \
                docker login --username "$DOCKER_USER" --password-stdin

            docker push "$IMAGE"
        '''
    }
}

def deployApp() {
    echo 'Deploying application... (placeholder only)'
}

return this
