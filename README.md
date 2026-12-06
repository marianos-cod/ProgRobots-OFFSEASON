# RobotsProg V8 com Pigeon

Código de robô em Java/WPILib com arquitetura IO na tração, rotas criadas pela equipe no PathPlanner, odometria com encoders e Pigeon 2, logs pelo AdvantageKit e visualização no AdvantageScope.

**Em desenvolvimento:** esta versão compila e executa as rotas no modelo de simulação, mas ainda precisa de calibração e validação física.

## Segurança durante os testes sem bumper

A saída de tensão do autônomo REAL permanece limitada a **40% da tensão nominal, até 4,8 V por lado**, por decisão de segurança da equipe. Essa limitação é intencional e foi preservada.

O limite atua sobre a tensão comandada; não representa uma velocidade física fixa. Deve ser considerado ao avaliar os tempos e a capacidade de seguir as trajetórias do PathPlanner.

## Implementado

- Tração diferencial com DriveIO e implementações REAL/SIM.
- Controle teleoperado com deadband, armação após controle neutro e modos normal/turbo.
- Autônomos `AutonomoOficial` e `Autonomo2`, com 14 arquivos de trajetória preservados.
- Pigeon 2 como fonte de heading da odometria real, junto aos encoders para distância e velocidade.
- Bloqueio/cancelamento do autônomo quando o gyro fica inválido, sem troca automática para heading pelas rodas.
- Logs de sensores, tensões solicitadas, pose estimada, validade da odometria e fonte do heading.
- Simulação da tração e elevador demonstrativo; assets e layout do AdvantageScope.

## Pendências para o robô físico

A lista detalhada está em [PENDENCIAS-ROBO-FISICO.md](PENDENCIAS-ROBO-FISICO.md).

- Conferir equipe, IDs CAN, tipo de motor e instalação dos sensores. **A configuração desta cópia é 10466.**
- Calibrar encoders, montagem/sinal do Pigeon, raio efetivo, redução e bitola; investigar saltos históricos no CAN 5.
- Validar sinais da tração, feedforward, erro de seguimento e restrições do plano compatíveis com o limite de segurança.
- Ampliar telemetria com alvo, erro, velocidades, saturação, etapa e identificação do build; obter logs da própria V8 no ensaio físico.
- Implementar os comandos de intake ausentes, elevador real e mecanismo de entrega. Atualmente, completar a rota não comprova coleta ou pontuação.

## Compilar e simular

Usar Java 17 e o ambiente WPILib 2026, na raiz do projeto:

```powershell
.\gradlew.bat build
.\gradlew.bat simulateJava -PmanualSim
```

`-PmanualSim` deixa a habilitação sob controle do operador. Sem essa opção, a tarefa configura início automático. `-PwithElevator` ativa a entrega com elevador matemático na simulação.

Versões preservadas: WPILib/GradleRIO 2026.2.1, Gradle 8.11, AdvantageKit 26.0.2, REVLib 2026.0.5, PathPlanner 2026.1.2 e Phoenix 6 26.3.1.

## Estado da validação

O build desta pasta passou antes da publicação. Os fontes coincidem com a V8 com Pigeon anteriormente testada: nove verificações de gyro e os dois autos executados em simulação isolada. Não há testes Gradle em `src/test`; os resultados de simulação não substituem validação CAN e ensaios físicos.

Publicar o repositório não instala o código no roboRIO. As pendências e os critérios de validação física estão documentados no arquivo indicado acima.
