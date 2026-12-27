
def setImageVersion() {
    echo 'Reading Maven application version...'

    def version = sh(
        script: 'mvn help:evaluate -Dexpression=project.version -q -DforceStdout',
        returnStdout: true
    ).trim()

    env.IMAGE_NAME = "somto93/docker-repo:${version}-${env.BUILD_NUMBER}"

    echo "Docker image: ${env.IMAGE_NAME}"
}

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

            docker build -t "$IMAGE_NAME" .

            printf '%s' "$DOCKER_PASS" | \
                docker login \
                --username "$DOCKER_USER" \
                --password-stdin

            docker push "$IMAGE_NAME"
        '''
    }
}

def deployApp() {
    echo 'Deploying application... (placeholder only)'
}

return this
