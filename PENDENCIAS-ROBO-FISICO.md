# Pendências para validação da V8 no robô físico

A saída do autônomo real está limitada a 40% da tensão nominal, até 4,8 V por lado, por decisão de segurança da equipe durante os testes sem bumper. A limitação foi preservada. Ela limita a tensão comandada e não representa uma velocidade física fixa.

## Hardware e configuração

- Conferir o número da equipe antes do envio: esta cópia está configurada para **10466** no código e em `.wpilib/wpilib_preferences.json`.
- Confirmar IDs CAN únicos: tração 10/11 à esquerda, 5/3 à direita e Pigeon 22, conforme o fonte.
- Confirmar motores, sensores e fiação. O fonte atual usa `kBrushed`, modelo CIM e encoder quadratura de 8192 contagens. Para motores NEO, tipo de motor, modelo e conversões precisam ser corrigidos em conjunto antes do acionamento.
- Verificar presença e recuperação dos dispositivos após desconexão/reset, incluindo a reaplicação de configurações voláteis.

## Odometria

- Conferir a montagem/calibração do Pigeon no Phoenix Tuner e o sentido positivo do yaw: girar o robô à esquerda deve aumentar o ângulo.
- Validar sinal, escala e associação de cada encoder. Uma volta de roda nominal de 6 polegadas equivale a aproximadamente 0,4788 m quando o sensor mede diretamente a roda. Sensor no motor exige considerar a redução.
- Medir raio efetivo, redução e bitola, validando reta medida e giros de 90/180 graus.
- Investigar os saltos suspeitos do encoder primário do CAN 5 vistos no REVLOG histórico: configuração, possível ID duplicado e interpretação dos dados precisam de checagem isolada.
- Acrescentar detecção de deslocamento/velocidade implausíveis. A checagem atual de movimento de 5 cm e a confirmação manual não comprovam sinal e escala corretos.
- Validar a pose inicial no campo antes do autônomo. O reset usa o offset entre gyro e pose, sem exigir zerar o Pigeon a cada início.

O Pigeon já fornece o heading na V8 desta pasta; os encoders continuam fornecendo distância e velocidade. A leitura precisa estar válida e finita. O limiar original de latência é menor que 0,25 s: a detecção de perda não é instantânea. Na perda, a estimativa mantém a última pose, a prontidão cai e o autônomo é cancelado. Não há troca automática para heading pelas rodas. Após recuperar o sinal, revalidar a pose antes de reiniciar.

## Seguimento das rotas

- Validar o contrato entre tensão positiva, avanço físico e encoders positivos. Existe uma inversão adicional de tensão somente no autônomo REAL; ela foi preservada e precisa ser conferida na bancada.
- Caracterizar feedforward e avaliar feedback local de velocidade das rodas.
- Compatibilizar velocidade/aceleração e tensão nominal do planejamento com o limite de segurança de 4,8 V. Os caminhos ainda usam tensão nominal de 12 V e velocidade máxima global de 3 m/s.
- Conferir as junções no PathPlanner, incluindo aproximadamente 13 cm entre o fim de `IrMesa2` e o início de `PrimeiraPeca`.
- Verificar erro e velocidade ao fim de cada trecho. Término pelo tempo da trajetória não confirma chegada precisa.
- Definir timeout e critério de estabilização do giro de 180 graus.
- Conferir a duração permitida pelo evento e selecionar explicitamente a rotina. O padrão é `AutonomoOficial`. `Autonomo2` termina em `irMesa` sem entrega final.

Os 14 arquivos de caminho e os dois autos foram preservados. As correções de planejamento dependem da estratégia pretendida pela equipe.

## Telemetria e AdvantageScope

- Registrar identificação do build, modo, auto selecionado, caminho/etapa ativa e motivo de término ou falha.
- Ampliar logs com pose alvo, erro de pose, velocidades desejadas/medidas e saturação da tensão.
- Separar pose estimada de verdade simulada. Hoje `Simulation/RobotPose` contém a estimativa também no REAL.
- Gerar um WPILOG da própria V8 durante o ensaio físico, identificado de forma a relacioná-lo ao código executado. Os WPILOG históricos de swerve não validam esta tração diferencial.
- Conferir unidades, origem e arena 7 × 7 m no AdvantageScope. A janela Field2d da SimGUI ainda conserva dimensões de outro campo.
- O CAD fornecido é rígido; publicar a altura do elevador não anima automaticamente suas peças.

## Coleta, entrega e elevador

- Implementar IntakeIO e registrar `enableIntake` e `disableIntake`. Ambos os autos chamam esses nomes, mas eles ainda não estão registrados; a biblioteca emite avisos e continua sem executar a ação.
- Implementar elevador real com sensor, referência, limites, alvos, timeout e estratégia de parada sob carga.
- Implementar entrega real. Atualmente `scoreSkystone` no REAL apenas mantém a tração parada por um segundo.
- Registrar inputs e estados do elevador para diagnóstico/replay, de forma equivalente à tração.

## Validação disponível

- `build --offline` aprovado nesta pasta antes da publicação; não existem testes Gradle em `src/test`.
- A mesma versão dos fontes passou em nove verificações com sensores simulados, incluindo gyro na odometria e cancelamento na perda da leitura.
- Os dois autos completaram sete trechos no ensaio isolado com scheduler de 20 ms. As durações ficaram entre 18,40 e 23,34 s, conforme a rota e o elevador simulado.
- Esses resultados validam o software no modelo utilizado. Comunicação CAN, montagem, calibração e seguimento físico ainda precisam dos ensaios acima.

Publicação no GitHub e instalação no roboRIO são etapas distintas. O envio físico deve usar a configuração da equipe conferida e não substitui validação de bancada.
