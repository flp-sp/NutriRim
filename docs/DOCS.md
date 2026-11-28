# Funcionalidades do NutriRim

## Nutricionista

### Criar conta e entrar
- Tela de cadastro com nome completo, e-mail e senha (mínimo de 8 caracteres, com letras e números). E-mail não pode repetir.
- Login por e-mail e senha. A mesma mensagem aparece para e-mail inexistente e senha errada.
- Funções: `AutenticacaoService.cadastrarNutricionista`, `AutenticacaoService.entrarNutricionista`, `NutricionistaDAO.salvar`, `NutricionistaDAO.buscarPorEmail`.

### Lista de pacientes
- Painel com os pacientes do nutricionista logado (nome, login, idade, estágio e modalidade).
- Funções: `PacienteService.listarDoNutricionistaLogado`, `PacienteDAO.listarPorNutricionista`.

### Cadastrar paciente
- Formulário com identificação, dados clínicos, antropometria, exames, prescrição e preferências. O IMC é calculado na hora.
- Ao salvar, o sistema gera o login (primeiro e último nome, sem acentos, com sufixo 001, 002... se repetir) e uma senha de 8 letras. A senha aparece só uma vez; no banco fica o hash.
- Funções: `PacienteService.cadastrar`, `GeradorCredenciais.gerarLoginBase`, `GeradorCredenciais.escolherLogin`, `GeradorCredenciais.gerarSenha`, `PacienteDAO.salvar`.

## Paciente

### Entrar
- Login gerado no cadastro (não diferencia maiúsculas) e a senha recebida do nutricionista.
- Funções: `AutenticacaoService.entrarPaciente`, `PacienteDAO.buscarPorLogin`.

### Meus dados
- Idade, sexo, peso, altura, IMC, tratamento, último exame e limites da prescrição.
- Funções: `Paciente.calcularIdade`, `Paciente.calcularImc`.

### Chatbot: registrar refeição
- O paciente descreve o que comeu; o Gemini devolve um JSON com descrição, calorias, proteína, sódio, potássio e fósforo; o sistema salva a refeição para o paciente logado e mostra os valores no chat.
- Mensagens que não descrevem refeição são recusadas.
- Funções: `ChatbotService.enviar`, `ModoRegistroRefeicao.interpretar`, `RefeicaoService.registrar`, `GeminiClient.gerar`.

### Chatbot: tirar dúvida
- O paciente pergunta sobre a alimentação. O Gemini recebe os dados do paciente, o consumo do dia comparado com a prescrição e as 5 mensagens anteriores da conversa (guardadas só enquanto o paciente está logado).
- Funções: `ModoDuvida.montarInstrucao`, `ModoDuvida.tratarResposta`, `HistoricoConversa`.

### Consumo do dia (dashboard)
- Total de proteína, sódio, potássio e fósforo do dia comparado com os limites, quantidade de refeições, calorias e lista das refeições.
- A métrica do dia é a soma das refeições, recalculada a cada registro e ao abrir a tela.
- Funções: `DashboardService.carregar`, `MetricaDiariaDAO.recalcularDoDia`, `MetricaDiariaDAO.compararComPrescricao`, `RefeicaoDAO.resumirDia`, `RefeicaoDAO.listarPorPacienteEData`.

## Comum
- Sair: encerra a sessão e apaga a memória do chatbot (`AutenticacaoService.sair`, `Sessao.encerrar`).
- Troca de telas: `Navegador.irPara`.
- Configuração: `.env` lido por `Ambiente`; conexão com o banco em `ConexaoBD`.

## Ainda a definir
- Regras e aparência dos alertas de limite no dashboard.
- Cálculo da TFGe pela CKD-EPI (exige creatinina) e cálculo dos limites por estágio ou modalidade.
- Recuperação de senha.
