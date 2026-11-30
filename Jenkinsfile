// =============================================================================
// Jenkinsfile de REFERENCIA — NO se ejecuta en este proyecto.
//
// El CI real corre en GitHub Actions (.github/workflows/ci.yml). Este archivo
// muestra el mismo pipeline escrito como en el material del curso (Unidad III),
// para dejar clara la equivalencia: mismos stages, mismo orden, mismo fail fast.
// No hay capturas de Jenkins porque no hay un servidor Jenkins para este proyecto.
// =============================================================================
pipeline {
    // Contenedor efímero con Java 17: cada ejecución parte de un ambiente limpio
    agent {
        docker {
            image 'eclipse-temurin:17-jdk'
            // Caché de dependencias Maven entre ejecuciones (equivale a "cache: maven")
            args '-v $HOME/.m2:/root/.m2'
        }
    }

    options {
        timestamps()
        timeout(time: 20, unit: 'MINUTES')
        // Equivale a "concurrency: cancel-in-progress" de Actions
        disableConcurrentBuilds(abortPrevious: true)
    }

    environment {
        MAVEN_ARGS = '-B --no-transfer-progress'
    }

    stages {
        // 1) ¿Compila? Lo más rápido primero
        stage('Build') {
            steps {
                sh './mvnw $MAVEN_ARGS package -DskipTests'
            }
        }

        // 2) Unitarias + regla de cobertura JaCoCo (≥ 80 % en validación)
        stage('Unit Tests') {
            steps {
                sh './mvnw $MAVEN_ARGS verify -DskipITs'
            }
            post {
                always {
                    junit 'target/surefire-reports/TEST-*.xml'
                    archiveArtifacts artifacts: 'target/site/jacoco/**', allowEmptyArchive: true
                }
            }
        }

        // 3) Integración: levanta la app y la llama por HTTP. Solo si lo anterior pasó
        stage('Integration Tests') {
            steps {
                sh './mvnw $MAVEN_ARGS verify -DskipUTs=true -Djacoco.skip=true'
            }
            post {
                always {
                    junit 'target/failsafe-reports/TEST-*.xml'
                }
            }
        }
    }

    post {
        failure {
            // En un equipo real aquí iría la notificación (Slack, correo) al autor del commit
            echo "El pipeline falló en el build ${env.BUILD_NUMBER}. Revisar el reporte de pruebas."
        }
        cleanup {
            cleanWs()
        }
    }
}
