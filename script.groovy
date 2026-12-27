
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

def buildImage(String imageName) {
    echo "Building Docker image: ${imageName}"

    withEnv(["DOCKER_IMAGE=${imageName}"]) {
        sh '''
            set -eu
            docker build -t "$DOCKER_IMAGE" .
        '''
    }
}

def dockerLogin() {
    echo 'Logging into Docker Hub...'

    withCredentials([
        usernamePassword(
            credentialsId: '7ddf2242-59e1-4d58-a19d-49417859b0f2',
            usernameVariable: 'DOCKER_USER',
            passwordVariable: 'DOCKER_PASS'
        )
    ]) {
        sh '''
            set -eu
            printf '%s' "$DOCKER_PASS" | \
                docker login \
                --username "$DOCKER_USER" \
                --password-stdin
        '''
    }
}

def dockerPush(String imageName) {
    echo "Pushing Docker image: ${imageName}"

    withEnv(["DOCKER_IMAGE=${imageName}"]) {
        sh '''
            set -eu
            docker push "$DOCKER_IMAGE"
        '''
    }
}

def deployApp() {
    echo 'Deploying application... (placeholder only)'
}

return this
