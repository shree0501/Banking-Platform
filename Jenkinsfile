pipeline {
  agent any
  stages {
    stage('Checkout') { steps { checkout scm } }
    stage('Test Account Service') { steps { dir('account-service') { sh 'mvn -B clean verify' } } }
    stage('Test Transaction Service') { steps { dir('transaction-service') { sh 'mvn -B clean verify' } } }
    stage('Build Frontend') { steps { dir('frontend') { sh 'npm ci && npm run build' } } }
    stage('Docker Build') { steps { sh 'docker compose build' } }
  }
  post { always { junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml' } }
}
