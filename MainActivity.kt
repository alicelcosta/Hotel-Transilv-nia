

const val nome_hotel = "Hotel Transilvânia"
const val senha_correta = "2678"
const val total_quartos = 20
const val litros_tanque = 42
const val max_hospedes = 15

data class Hospede(
    var nome: String,
    val registro: String
)

var nomeUsuario = ""
var totalReservasConfirmadas = 0
var quantidadeHospedes = 0
var quantidadeEventos = 0
var receitaHospedagem = 0.0
var receitaEventos = 0.0
var contadorRegistro = 1

val quartosOcupados = BooleanArray(total_quartos + 1) // índices 1..20
val listaHospedes = mutableListOf<Hospede>()


//  FUNÇÕES AUXILIARES


fun lerSimNao(mensagem: String): Boolean {
    print(mensagem)
    var resposta = readln().uppercase().trim()
    while (resposta != "S" && resposta != "N") {
        print("Comando inválido. Digite S ou N: ")
        resposta = readln().uppercase().trim()
    }
    return resposta == "S"
}

fun contarQuartosOcupados(): Int = (1..total_quartos).count { quartosOcupados[it] }

fun exibirMapaQuartos() {
    println("\nMapa de Quartos (L - Livre | O - Ocupado)")
    var quartoAtual = 1
    for (linha in 1..4) {
        val linhaQuartos = mutableListOf<String>()
        for (coluna in 1..5) {
            val status = if (quartosOcupados[quartoAtual]) "O" else "L"
            linhaQuartos.add("%02d:%s".format(quartoAtual, status))
            quartoAtual++
        }
        println(linhaQuartos.joinToString("   "))
    }
    println("")
}


//  MAIN E LOGIN

fun main() {
    println("Bem-vindo(a) ao $nome_hotel!")
    print("Digite o nome de usuário: ")
    nomeUsuario = (readLine() ?: "").trim()

    if (!realizarLogin()) {
        println("Acesso negado! Sistema bloqueado devido ao excesso de tentativas.")
        exitProcess(1)
    }

    println("\nBem-vindo ao $nome_hotel, $nomeUsuario. É um imenso prazer ter você por aqui!")
    inicio()
}

fun realizarLogin(): Boolean {
    var tentativasRestantes = 3

    while (tentativasRestantes > 0) {
        print("Digite a senha (obrigatória): ")
        val senhaDigitada = readln()

        if (senhaDigitada == senha_correta) return true

        tentativasRestantes--
        if (tentativasRestantes > 0) {
            println("Senha incorreta! Você ainda tem $tentativasRestantes tentativa(s).")
        }
    }
    return false
}




//  MENU PRINCIPAL

fun inicio() {
    while (true) {
        println()
        println("===== HOTEL TRANSILVÂNIA =====")
        println("1 - Reservas")
        println("2 - Hóspedes")
        println("3 - Eventos")
        println("4 - Ar-Condicionado")
        println("5 - Abastecimento")
        println("6 - Relatórios")
        println("7 - Sair")
        print("Escolha uma opção: ")

        when (readln().toIntOrNull()) {
            1 -> reservaQuartos()
            2 -> cadastrarHospedes()
            3 -> eventos()
            4 -> arCondicionado()
            5 -> abastecimento()
            6 -> relatorioOperacional()
            7 -> sairHotel()
            else -> println("Opção inválida.")
        }
    }
}




//  1. RESERVAS DE QUARTOS

fun reservaQuartos() {
    var continuar = true

    while (continuar) {
        println("\n===== RESERVAS DE QUARTOS =====")

        if (contarQuartosOcupados() == total_quartos) {
            println("Todos os quartos estão ocupados no momento.")
            return
        }

        print("Informe o valor da diária: ")
        val valorDiaria = readln().replace(",", ".").toDoubleOrNull() ?: -1.0

        print("Informe a quantidade de diárias (1-30): ")
        val qtdDiarias = readln().toIntOrNull() ?: -1

        if (valorDiaria <= 0 || qtdDiarias !in 1..30) {
            println("Valor inválido.")
            continue
        }

        print("Informe o nome do hóspede: ")
        val nomeHospede = readln().trim()
        if (nomeHospede.isBlank()) {
            println("Nome inválido.")
            continue
        }

        // Tipo de quarto (valida a entrada)
        var fator = 1.00
        var nomeTipo = "Standard"
        var tipoValido = false
        while (!tipoValido) {
            print("Tipo de quarto (S - Standard / E - Executivo / L - Luxo): ")
            when (readln().uppercase().trim()) {
                "S" -> { fator = 1.00; nomeTipo = "Standard"; tipoValido = true }
                "E" -> { fator = 1.35; nomeTipo = "Executivo"; tipoValido = true }
                "L" -> { fator = 1.65; nomeTipo = "Luxo"; tipoValido = true }
                else -> println("Tipo inválido. Use S, E ou L.")
            }
        }

        // Escolha do quarto
        var quartoEscolhido = 0
        var quartoValido = false
        while (!quartoValido) {
            print("Escolha um quarto (1-$total_quartos): ")
            quartoEscolhido = readln().toIntOrNull() ?: 0

            if (quartoEscolhido !in 1..total_quartos) {
                println("Número do quarto inválido. Escolha de 1 a $total_quartos.")
            } else if (quartosOcupados[quartoEscolhido]) {
                println("Quarto já está ocupado.")
                val livres = (1..total_quartos).filter { !quartosOcupados[it] }
                println("Quartos disponíveis: ${livres.joinToString(", ")}")
            } else {
                quartoValido = true
            }
        }

        val subtotal = valorDiaria * qtdDiarias * fator
        val taxaServico = subtotal * 0.10
        val totalFinal = subtotal + taxaServico

        println("\nResumo:")
        println("Hóspede: %s".format(nomeHospede))
        println("Quarto: %d (%s)".format(quartoEscolhido, nomeTipo))
        println("Subtotal: R$ %.2f".format(subtotal))
        println("Taxa de serviço (10%%): R$ %.2f".format(taxaServico))
        println("Total: R$ %.2f".format(totalFinal))

        if (lerSimNao("\n$nomeHospede, confirma a reserva? (S/N): ")) {
            quartosOcupados[quartoEscolhido] = true
            totalReservasConfirmadas++
            receitaHospedagem += totalFinal
            println("Reserva efetuada com sucesso!")
        } else {
            println("Reserva não efetuada.")
        }

        exibirMapaQuartos()

        if (!lerSimNao("Deseja fazer outra reserva? (S/N): ")) {
            continuar = false
        }
    }
}



//  2. CADASTRO DE HÓSPEDES

fun cadastrarHospedes() {
    while (true) {
        println("\n===== CADASTRO DE HÓSPEDES =====")
        println("1. Cadastrar")
        println("2. Pesquisar por nome exato")
        println("3. Pesquisar por prefixo")
        println("4. Listar hóspedes (A-Z)")
        println("5. Atualizar cadastro")
        println("6. Remover cadastro")
        println("7. Voltar ao Menu Principal")
        print("Escolha uma opção: ")

        when (readln().toIntOrNull()) {
            1 -> {
                if (listaHospedes.size >= max_hospedes) {
                    println("Máximo de cadastros atingido.")
                } else {
                    print("Nome do hóspede: ")
                    val nome = readln().trim()

                    if (nome.isBlank()) {
                        println("Valor inválido.")
                    } else if (listaHospedes.any { it.nome.equals(nome, ignoreCase = true) }) {
                        println("Hóspede já cadastrado.")
                    } else {
                        val registro = "Hóspede nº %d".format(contadorRegistro++)
                        listaHospedes.add(Hospede(nome, registro))
                        quantidadeHospedes++
                        println("Hóspede cadastrado com sucesso.")
                    }
                }
            }

            2 -> {
                print("Informe o nome completo do hóspede: ")
                val nomeBusca = readln().trim()
                val encontrado = listaHospedes.find { it.nome.equals(nomeBusca, ignoreCase = true) }

                if (encontrado != null) {
                    println("Hóspede %s foi encontrado.".format(encontrado.nome))
                } else {
                    println("Hóspede não encontrado.")
                }
            }

            3 -> {
                print("Informe o prefixo do nome: ")
                val prefixo = readln().trim()

                if (prefixo.isBlank()) {
                    println("Valor inválido.")
                } else {
                    val resultados = listaHospedes.filter { it.nome.startsWith(prefixo, ignoreCase = true) }

                    if (resultados.isNotEmpty()) {
                        println("Resultados:")
                        resultados.forEachIndexed { i, h -> println("[%d] %s".format(i + 1, h.nome)) }
                    } else {
                        println("Hóspede não encontrado.")
                    }
                }
            }

            4 -> {
                if (listaHospedes.isEmpty()) {
                    println("Não há hóspedes cadastrados.")
                } else {
                    println("\n--- Lista de Hóspedes (A-Z) ---")
                    listaHospedes.sortedBy { it.nome.lowercase() }
                        .forEachIndexed { i, h -> println("[%d] %s (%s)".format(i + 1, h.nome, h.registro)) }
                }
            }

            5 -> {
                if (listaHospedes.isEmpty()) {
                    println("Não há hóspedes para atualizar.")
                } else {
                    println("\n--- Atualizar Cadastro ---")
                    val ordenada = listaHospedes.sortedBy { it.nome.lowercase() }
                    ordenada.forEachIndexed { i, h -> println("[%d] %s".format(i + 1, h.nome)) }

                    print("Digite o número do hóspede que deseja atualizar: ")
                    val indice = readln().toIntOrNull()

                    if (indice != null && indice in 1..ordenada.size) {
                        print("Novo nome: ")
                        val novoNome = readln().trim()

                        if (novoNome.isBlank()) {
                            println("Nome inválido.")
                        } else if (listaHospedes.any { it.nome.equals(novoNome, ignoreCase = true) }) {
                            println("Já existe um hóspede com esse nome.")
                        } else {
                            ordenada[indice - 1].nome = novoNome
                            println("Operação realizada com sucesso.")
                        }
                    } else {
                        println("Índice inválido.")
                    }
                }
            }

            6 -> {
                if (listaHospedes.isEmpty()) {
                    println("Não há hóspedes para remover.")
                } else {
                    println("\n--- Remover Cadastro ---")
                    val ordenada = listaHospedes.sortedBy { it.nome.lowercase() }
                    ordenada.forEachIndexed { i, h -> println("[%d] %s".format(i + 1, h.nome)) }

                    print("Digite o número do hóspede que deseja remover: ")
                    val indice = readln().toIntOrNull()

                    if (indice != null && indice in 1..ordenada.size) {
                        listaHospedes.remove(ordenada[indice - 1])
                        quantidadeHospedes--
                        println("Operação realizada com sucesso.")
                    } else {
                        println("Índice inválido.")
                    }
                }
            }

            7 -> {
                println("Voltando ao menu principal...")
                return
            }

            else -> println("Opção inválida!")
        }
    }
}



//  3. EVENTOS

fun eventos() {
    println("\n===== CENTRAL DE EVENTOS =====")

    // Parte A - Capacidade e seleção de auditório
    print("Informe o número de convidados: ")
    val convidados = readln().toIntOrNull() ?: -1

    if (convidados <= 0 || convidados > 350) {
        println("Número de convidados inválido.")
        return
    }
    println("Número de convidados válido.")

    val auditorio: String
    var cadeirasAdicionais = 0

    if (convidados <= 220) {
        auditorio = "Laranja"
        if (convidados > 150) {
            cadeirasAdicionais = convidados - 150
            println("Auditório selecionado: $auditorio ($cadeirasAdicionais cadeiras adicionais)")
        } else {
            println("Auditório selecionado: $auditorio")
        }
    } else {
        auditorio = "Colorado"
        println("Auditório selecionado: $auditorio")
    }

    // Parte B - Agenda e disponibilidade
    print("Informe o dia da semana (ex: segunda, terca, sexta): ")
    val dia = readln().lowercase().trim()

    val diasUteis = listOf("segunda", "terca", "terça", "quarta", "quinta", "sexta")
    val fimDeSemana = listOf("sabado", "sábado", "domingo")

    if (dia in diasUteis) {
        println("\n=======================================================")
        println(" HORÁRIOS DISPONÍVEIS - SEGUNDA A SEXTA (07h às 23h)")
        println("=======================================================")
        println("[07h] [08h] [09h] [10h] [11h] [12h] [13h] [14h]")
        println("[15h] [16h] [17h] [18h] [19h] [20h] [21h] [22h] [23h]")
        println("=======================================================")
    } else if (dia in fimDeSemana) {
        println("\n=======================================================")
        println(" HORÁRIOS DISPONÍVEIS - SÁBADO E DOMINGO (07h às 15h)")
        println("=======================================================")
        println("[07h] [08h] [09h] [10h] [11h] [12h] [13h] [14h] [15h]")
        println("=======================================================\n")
    } else {
        println("Dia da semana indisponível.")
        return
    }

    print("Informe o horário inicial do evento (07 a 23): ")
    val horaInicio = readln().toIntOrNull() ?: -1

    print("Informe a duração do evento em horas (1 a 12): ")
    val duracao = readln().toIntOrNull() ?: -1

    if (duracao !in 1..12) {
        println("Duração inválida. O evento deve durar de 1 a 12 horas.")
        return
    }

    val horaFim = horaInicio + duracao

    if (dia in diasUteis && (horaInicio < 7 || horaFim > 23)) {
        println("Auditório indisponível. Em dias úteis, o evento deve iniciar a partir das 07h e encerrar até às 23h.")
        return
    } else if (dia in fimDeSemana && (horaInicio < 7 || horaFim > 15)) {
        println("Auditório indisponível. Em fins de semana, o evento deve iniciar a partir das 07h e encerrar até às 15h.")
        return
    }

    print("Qual o nome da empresa contratante: ")
    val nomeEmpresa = readln().trim()
    println("Auditório reservado.")

    // Parte C - Equipe de garçons (arredondamento para cima)
    val garconsBase = (convidados + 12 - 1) / 12
    val garconsReforco = duracao / 2
    val totalGarcons = garconsBase + garconsReforco
    val custoGarcons = totalGarcons * duracao * 10.50

    // Parte D - Buffet
    val quantidadeCafe = convidados * 0.2
    val custoCafe = quantidadeCafe * 0.80

    val quantidadeAgua = convidados * 0.5
    val custoAgua = quantidadeAgua * 0.40

    val quantidadeSalgados = convidados * 7
    val custoSalgados = quantidadeSalgados * 0.34

    val custoBuffet = custoCafe + custoAgua + custoSalgados
    val totalGeral = custoGarcons + custoBuffet

    // Parte E - Relatório técnico
    val descricaoAuditorio =
        if (cadeirasAdicionais > 0) "$auditorio ($cadeirasAdicionais cadeiras adicionais)" else auditorio

    println("\n----------------------------------------------------")
    println("  Relatório do Evento")
    println("Auditório: %s".format(descricaoAuditorio))
    println("Empresa: %s".format(nomeEmpresa))
    println("Data/Hora: %s das %dh às %dh".format(dia, horaInicio, horaFim))
    println("Convidados: %d | Duração: %d horas".format(convidados, duracao))
    println("Garçons necessários: %d".format(totalGarcons))
    println("----------------------------------------------------")
    println("Custo com garçons: R$ %.2f".format(custoGarcons))
    println("Buffet - Café: %.1f L | Água: %.1f L | Salgados: %d un".format(quantidadeCafe, quantidadeAgua, quantidadeSalgados))
    println("Custo do buffet: R$ %.2f".format(custoBuffet))
    println("----------------------------------------------------")
    println("Total do Evento: R$ %.2f".format(totalGeral))
    println("----------------------------------------------------")

    if (lerSimNao("Confirmar reserva? (S/N): ")) {
        quantidadeEventos++
        receitaEventos += totalGeral
        println("Reserva efetuada com sucesso.")
    } else {
        println("Reserva não efetuada.")
    }
}




//  4. AR-CONDICIONADO

fun arCondicionado() {
    var empresaBarata = ""
    var menorValor = Double.MAX_VALUE
    var empresaCara = ""
    var maiorValor = 0.0
    var totalEmpresas = 0
    var continuar = true

    println("\n===== AR-CONDICIONADO - COMPARATIVO TÉCNICO =====")

    while (continuar) {
        println("\n--- Cadastro de Empresa ---")
        print("Nome da empresa: ")
        val nomeEmpresa = readln().trim()

        print("Valor por aparelho (R$): ")
        val valorPorAparelho = readln().replace(",", ".").toDoubleOrNull() ?: 0.0

        print("Quantidade de aparelhos: ")
        val qtdAparelhos = readln().toIntOrNull() ?: 0

        print("Percentual de desconto (%): ")
        val percentualDesconto = readln().replace(",", ".").toDoubleOrNull() ?: 0.0

        print("Quantidade mínima para desconto: ")
        val qtdMinima = readln().toIntOrNull() ?: 0

        print("Valor fixo de deslocamento (R$): ")
        val deslocamento = readln().replace(",", ".").toDoubleOrNull() ?: 0.0

        if (nomeEmpresa.isBlank() || valorPorAparelho <= 0 || qtdAparelhos <= 0) {
            println("Dados inválidos. Informe nome, valor e quantidade maiores que zero.")
            continue
        }

        val valorTotal = calcularOrcamento(
            valorPorAparelho, qtdAparelhos, percentualDesconto, qtdMinima, deslocamento
        )
        totalEmpresas++

        if (totalEmpresas == 1 || valorTotal > maiorValor) {
            maiorValor = valorTotal
            empresaCara = nomeEmpresa
        }
        if (totalEmpresas == 1 || valorTotal < menorValor) {
            menorValor = valorTotal
            empresaBarata = nomeEmpresa
        }

        println("O serviço de %s custará R$ %.2f".format(nomeEmpresa, valorTotal))

        if (!lerSimNao("\nDeseja informar novos dados? (S/N): ")) {
            if (totalEmpresas >= 2) {
                continuar = false
            } else {
                println("É necessário informar ao menos duas empresas para exibir o comparativo final.")
            }
        }
    }

    val diferencaPercentual = ((maiorValor - menorValor) / menorValor) * 100

    println("\n----------------- Resumo Final -----------------")
    println("O orçamento de menor valor é o de %s por R$ %.2f".format(empresaBarata, menorValor))
    println("O orçamento de maior valor é o de %s por R$ %.2f".format(empresaCara, maiorValor))
    println("A diferença percentual entre a melhor e a pior proposta é de %.2f%%".format(diferencaPercentual))
    println("------------------------------------------------")
}

fun calcularOrcamento(
    valorAparelho: Double,
    quantidade: Int,
    percentualDesconto: Double,
    qtdMinima: Int,
    deslocamento: Double
): Double {
    val brutoTotal = valorAparelho * quantidade
    val desconto = if (quantidade >= qtdMinima) brutoTotal * (percentualDesconto / 100.0) else 0.0
    return brutoTotal - desconto + deslocamento
}



//  5. ABASTECIMENTO

fun melhorCombustivel(alcool: Double, gasolina: Double): Pair<String, Double> =
    if (alcool <= gasolina * 0.70) "Álcool" to alcool else "Gasolina" to gasolina

fun lerPreco(mensagem: String): Double {
    print(mensagem)
    return readln().replace(",", ".").toDoubleOrNull() ?: 0.0
}

fun abastecimento() {
    println("\n===== ABASTECIMENTO =====")

    println("--- Posto Wayne Oil ---")
    val alcoolWayne = lerPreco("Preço do Álcool: ")
    val gasolinaWayne = lerPreco("Preço da Gasolina: ")

    println("\n--- Posto Stark Petrol ---")
    val alcoolStark = lerPreco("Preço do Álcool: ")
    val gasolinaStark = lerPreco("Preço da Gasolina: ")

    if (alcoolWayne <= 0 || gasolinaWayne <= 0 || alcoolStark <= 0 || gasolinaStark <= 0) {
        println("Preços inválidos. Todos os valores devem ser maiores que zero.")
        return
    }

    val (combWayne, precoWayne) = melhorCombustivel(alcoolWayne, gasolinaWayne)
    val (combStark, precoStark) = melhorCombustivel(alcoolStark, gasolinaStark)

    val totalWayne = precoWayne * litros_tanque
    val totalStark = precoStark * litros_tanque

    println("\nWayne Oil: melhor opção = %s | Total (%dL) = R$ %.2f".format(combWayne, litros_tanque, totalWayne))
    println("Stark Petrol: melhor opção = %s | Total (%dL) = R$ %.2f".format(combStark, litros_tanque, totalStark))

    val melhorPosto = if (totalWayne <= totalStark) "Wayne Oil" else "Stark Petrol"
    val melhorComb = (if (totalWayne <= totalStark) combWayne else combStark).lowercase()

    println("\n%s, é mais barato abastecer com %s no posto %s.".format(nomeUsuario, melhorComb, melhorPosto))
}



//  6. RELATÓRIOS OPERACIONAIS

fun relatorioOperacional() {
    val ocupados = contarQuartosOcupados()
    val taxaOcupacao = (ocupados.toDouble() / total_quartos) * 100
    val receitaTotal = receitaHospedagem + receitaEventos

    println("\n RELATÓRIO OPERACIONAL - $nome_hotel ")
    println("Total de reservas de quartos confirmadas: $totalReservasConfirmadas")
    println("Taxa de ocupação atual: %.2f%% (%d/%d quartos)".format(taxaOcupacao, ocupados, total_quartos))
    println("Quantidade de hóspedes cadastrados: $quantidadeHospedes")
    println("Quantidade de eventos confirmados: $quantidadeEventos")
    println("----------------------------------------------")
    println("RECEITA ACUMULADA")
    println("----------------------------------------------")
    println("Hospedagem: R$ %.2f".format(receitaHospedagem))
    println("Eventos:    R$ %.2f".format(receitaEventos))
    println("----------------------------------------------")
    println("Total geral: R$ %.2f".format(receitaTotal))
    println()
}



//  7. SAIR

fun sairHotel() {
    if (lerSimNao("Deseja sair? (S/N): ")) {
        println("Obrigado por utilizar o $nome_hotel, $nomeUsuario! Até logo!")
        exitProcess(0)
    } else {
        println("Voltando ao menu principal...")
    }
}
