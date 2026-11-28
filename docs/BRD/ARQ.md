# Arquitetura
Estrutura em camadas seguindo o padrão MVC (Model, View, Controller) com DAO, para a separação estrita de responsabilidades.

## Padrões de projeto adicionais
Uso de pelo menos 2 (dois) padrões de projeto adicionais, justificados no README, como Singleton (ex.: na conexão com o banco), Strategy, Factory, Observer ou Builder.
> Caso não seja viável, faça apenas um ou ignore

Decisão final:
- **Singleton**: a conexão com o banco (`ConexaoBD`) e a sessão do usuário logado (`Sessao`) existem uma única vez durante a execução. Isso evita abrir várias conexões com o Neon e garante que todas as telas vejam o mesmo usuário.
- **Strategy**: o chatbot tem dois modos, registro de refeição e dúvida. Cada modo é uma estratégia que monta o prompt e trata a resposta do Gemini do seu jeito; o chatbot troca de estratégia sem mudar o restante do código.

## Desenvolvimento
O núcleo do sistema (model, dao e service) deve ser independente da interface: nenhuma classe dessas camadas pode importar classes do JavaFX;

## Relatórios
Elabore um plano de contingência e escalabilidade para períodos de tráfego intenso e picos de demanda.
> Obrigatório, mas não urgente: apenas um relatório chamado `PLANO_ESCALABILIDADE.md`, não é para implementar.
