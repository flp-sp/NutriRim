# Arquitetura
Estrutura em camadas seguindo o padrão MVC (Model, View, Controller) com DAO, para a separação estrita de responsabilidades.

## Padrões de projeto adicionais
Uso de pelo menos 2 (dois) padrões de projeto adicionais, justificados no README, como Singleton (ex.: na conexão com o banco), Strategy, Factory, Observer ou Builder.
> Caso não seja viável, faça apenas um ou ignore
> Decisão final: a definir.

## Desenvolvimento
O núcleo do sistema (model, dao e service) deve ser independente da interface: nenhuma classe dessas camadas pode importar classes do JavaFX;

## Relatórios
Elabore um plano de contingência e escalabilidade para períodos de tráfego intenso e picos de demanda.
> Obrigatório, mas não urgente: apenas um relatório chamado `PLANO_ESCALABILIDADE.md`, não é para implementar.
