
def gv

pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

    tools {
        maven 'Maven'
        jdk 'JDK-25'
    }

    stages {

        stage('Check Commit Author') {
            steps {
                script {
                    def commitEmail = sh(
                        script: 'git log -1 --format=%ce',
                        returnStdout: true
                    ).trim()

                    echo "Latest commit email: ${commitEmail}"

                    env.SKIP_CI = (
                        commitEmail == 'jenkins-ci@example.com'
                    ) ? 'true' : 'false'

                    if (env.SKIP_CI == 'true') {
                        echo 'Jenkins version bump detected.'
                        echo 'Skipping CI/CD stages.'
                    }
                }
            }
        }

        stage('Increment Version') {
            when {
                expression {
                    env.SKIP_CI != 'true'
                }
            }

            steps {
                echo 'Incrementing application version...'

                sh '''
                    mvn build-helper:parse-version versions:set \
                      -DnewVersion='${parsedVersion.majorVersion}.${parsedVersion.minorVersion}.${parsedVersion.nextIncrementalVersion}' \
                      versions:commit
                '''
            }
        }

        stage('Set Image Version') {
            when {
                expression {
                    env.SKIP_CI != 'true'
                }
            }

            steps {
                script {
                    def version = sh(
                        script: 'mvn help:evaluate -Dexpression=project.version -q -DforceStdout',
                        returnStdout: true
                    ).trim()

                    env.IMAGE_NAME = "somto93/docker-repo:${version}-${env.BUILD_NUMBER}"

                    echo "Docker image: ${env.IMAGE_NAME}"
                }
            }
        }

        stage('init') {
            when {
                expression {
                    env.SKIP_CI != 'true'
                }
            }

            steps {
                script {
                    gv = load 'script.groovy'
                }
            }
        }

        stage('Build JAR') {
            when {
                expression {
                    env.SKIP_CI != 'true'
                }
            }

            steps {
                sh 'mvn clean package'
            }
        }

        stage('Build and Push Image') {
            when {
                expression {
                    env.SKIP_CI != 'true'
                }
            }

            steps {
                script {
                    def imageName = env.IMAGE_NAME

                    echo "Building and pushing: ${imageName}"

                    gv.buildImage(imageName)
                    gv.dockerLogin()
                    gv.dockerPush(imageName)
                }
            }
        }

        stage('Check Branch') {
            when {
                expression {
                    env.SKIP_CI != 'true'
                }
            }

            steps {
                sh '''
                    echo "BRANCH_NAME=$BRANCH_NAME"
                    echo "GIT_BRANCH=$GIT_BRANCH"
                    git branch -a
                    git status
                '''
            }
        }

        stage('Deploy') {
            when {
                expression {
                    env.SKIP_CI != 'true'
                }
            }

            steps {
                script {
                    gv.deployApp()
                }

                sh 'echo complete'
                sh 'echo everything is now set'
            }
        }

        stage('Commit Version Update') {
            when {
                expression {
                    env.SKIP_CI != 'true'
                }
            }

            steps {
                script {
                    echo 'Committing updated Maven version to GitHub...'

                    withCredentials([
                        gitUsernamePassword(
                            credentialsId: 'gitlogindetails',
                            gitToolName: 'Default'
                        )
                    ]) {
                        sh '''
                            set -eu

                            git config user.name "Jenkins CI"
                            git config user.email "jenkins-ci@example.com"

                            git remote set-url origin \
                              https://github.com/Somto93/jenkins-basic-demo.git

                            git add pom.xml

                            if git diff --cached --quiet; then
                                echo "No version changes to commit."
                                exit 0
                            fi

                            git commit -m "CI: version bump"

                            echo "Checking remote branch..."
                            git fetch origin dev

                            if ! git merge-base --is-ancestor origin/dev HEAD; then
                                echo "ERROR: Remote dev has changed."
                                echo "Push cancelled to avoid conflicts."
                                exit 1
                            fi

                            git push origin HEAD:dev

                            echo "Version committed and pushed successfully."
                        '''
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline completed successfully without issue.'
        }

        failure {
            echo 'Pipeline failed. Check console output.'
        }
    }
}
