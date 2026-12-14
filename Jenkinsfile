pipeline {
    agent  { label 'banking-wsl' }
      
    options {
        skipDefaultCheckout()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                sh 'git log -1 --format="Checked-out commit: %h %s"'
            }
        }

        stage('Verify repository files') {
            steps {
                sh '''
                    set -eu
                    test -f pom.xml
                    echo "Root POM found"

                    test -f api-gateway/Dockerfile
                    echo "Gateway Dockerfile found"
                '''
            }
        }

        stage('Maven Build') {
    tools {
        maven 'maven-3.9'
    }
    steps {
        sh 'mvn -version'
        sh 'mvn -B clean verify'
    }
}

        stage('Build API Gateway Image') {
    steps {
        sh '''
            set -eu

            printf 'Jenkins node: %s\n' "${NODE_NAME:-unknown}"
            printf 'PATH: %s\n' "$PATH"
           command -v docker || {
          echo 'Docker CLI is missing from this build shell PATH'
            exit 1
             }
            docker version
            image="banking-api-gateway:ci-${BUILD_NUMBER}"
            docker build -f api-gateway/Dockerfile -t "$image" api-gateway
            docker image ls "$image"
        '''
    }
            
}

     stage('Scan API Gateway Image') {
    steps {
        sh '''
            set -eu
            image="banking-api-gateway:ci-${BUILD_NUMBER}"
            archive="$(mktemp "$PWD/gateway-image.XXXXXX")"
            trap 'rm -f "$archive"' EXIT

            docker save --output "$archive" "$image"
            docker run --rm \
                --mount "type=bind,source=$archive,target=/scan/image.tar,readonly" \
                aquasec/trivy:0.69.3 image \
                --input /scan/image.tar \
                --scanners vuln \
                --severity CRITICAL \
                --exit-code 1
        '''
    }
}
    }
}
