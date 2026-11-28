package com.example.hoteltransilvania

// ===================== DADOS GLOBAIS =====================
const val NOME_HOTEL = "Hotel Transilvania"
const val TOTAL_QUARTOS = 20

var nomeUsuario = ""

var totalReservasConfirmadas = 0
var quantidadeEventos = 0
var receitaHospedagem = 0.0
var receitaEventos = 0.0

// Índices 1..20 usados (posição 0 ignorada)
val quartos = BooleanArray(TOTAL_QUARTOS + 1) { false }

data class Hospede(
    var nome: String,
    val registro: String
)

val listaHospedes = mutableListOf<Hospede>()
var contadorOrdem = 1

// ===================== MAIN =====================
fun main() {
    println("🦇 Bem-vindo(a) ao $NOME_HOTEL! 🦇")
    print("Digite o nome de usuário: ")
    nomeUsuario = readln().trim()

    var tentativasRestantes = 3
    var autenticado = false
    val senhaCorreta = "2678"

    while (tentativasRestantes > 0 && !autenticado) {
        print("Digite a senha (obrigatória): ")
        val senhaDigitada = readln()

        if (senhaDigitada == senhaCorreta) {
            autenticado = true
        } else {
            tentativasRestantes--
            if (tentativasRestantes > 0) {
                println("Senha incorreta! Você ainda tem $tentativasRestantes tentativa(s).")
            } else {
                println("Acesso negado! Sistema bloqueado devido ao excesso de tentativas.")
            }
        }
    }

    if (!autenticado) return

    println("Bem-vindo ao $NOME_HOTEL, $nomeUsuario. O Conde Drácula tem o imenso prazer de recebê-lo(a)!")

    var executando = true
    while (executando) {
        executando = menuPrincipal()
    }
}

// Retorna false quando o usuário decide sair
fun menuPrincipal(): Boolean {
    println("\nMenu Principal")
    println("1. Reservas de Quartos")
    println("2. Cadastro de Hóspedes")
    println("3. Eventos")
    println("4. Ar-Condicionado")
    println("5. Abastecimento")
    println("6. Relatórios Operacionais")
    println("7. Sair")
    print("Escolha uma opção: ")

    when (readln().toIntOrNull()) {
        1 -> reservaQuartos()
        2 -> cadastrarHospedes()
        3 -> eventos()
        4 -> arCondicionado()
        5 -> abastecimento()
        6 -> relatorioOperacional()
        7 -> return !sairHotel()
        else -> println("Opção inválida!")
    }
    return true
}

fun lerSimNao(mensagem: String): Boolean {
    print(mensagem)
    var resposta = readln().uppercase().trim()
    while (resposta != "S" && resposta != "N") {
        print("Comando inválido. Digite S ou N: ")
        resposta = readln().uppercase().trim()
    }
    return resposta == "S"
}

fun contarQuartosOcupados(): Int = quartos.count { it }

// ===================== RESERVA DE QUARTOS =====================
fun reservaQuartos() {
    var continuar = true

    while (continuar) {
        println("\n[Reservas]")
        print("Informe o valor da diária: ")
        val valorDiaria = readln().toDoubleOrNull() ?: 0.0

        print("Informe a quantidade de diárias (1-30): ")
        val qtdDiarias = readln().toIntOrNull() ?: 0

        if (valorDiaria <= 0 || qtdDiarias !in 1..30) {
            println("Valor inválido")
            continue
        }

        print("Informe o nome do hóspede: ")
        val nomeHospede = readln().trim()

        print("Tipo de quarto (S/E/L): ")
        val tipoQuarto = readln().uppercase().trim()

        val (fator, nomeTipo) = when (tipoQuarto) {
            "S" -> 1.00 to "Standard"
            "E" -> 1.35 to "Executivo"
            "L" -> 1.65 to "Luxo"
            else -> 1.00 to "Standard"
        }

        if (quartos.drop(1).all { it }) {
            println("Todos os quartos estão ocupados!")
            return
        }

        var quartoEscolhido = 0
        var quartoValido = false

        while (!quartoValido) {
            print("Escolha um quarto (1-$TOTAL_QUARTOS): ")
            quartoEscolhido = readln().toIntOrNull() ?: 0

            if (quartoEscolhido !in 1..TOTAL_QUARTOS) {
                println("Número do quarto inválido. Escolha de 1 a $TOTAL_QUARTOS.")
            } else if (quartos[quartoEscolhido]) {
                println("Quarto já está ocupado")
                val livres = (1..TOTAL_QUARTOS).filter { !quartos[it] }
                println("Quartos disponíveis: " + livres.joinToString(", "))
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
            quartos[quartoEscolhido] = true
            totalReservasConfirmadas++
            receitaHospedagem += totalFinal
            println("Reserva efetuada com sucesso!")
        } else {
            println("Reserva não efetuada.")
        }

        println("\nMapa de Quartos (L - Livres e O - Ocupados)")
        var quartoAtual = 1
        for (linha in 1..4) {
            val linhaQuartos = mutableListOf<String>()
            for (coluna in 1..5) {
                val status = if (quartos[quartoAtual]) "O" else "L"
                linhaQuartos.add("%02d:%s".format(quartoAtual, status))
                quartoAtual++
            }
            println(linhaQuartos.joinToString("   "))
        }
        println("-----------------------------")

        // Pergunta se quer fazer outra reserva
        continuar = lerSimNao("\nDeseja fazer outra reserva? (S/N): ")
    }
}

// ===================== CADASTRO DE HÓSPEDES =====================
fun cadastrarHospedes() {
    while (true) {
        println(
            """
            
            [Cadastro de Hóspedes]
            1. Cadastrar
            2. Pesquisar por nome exato
            3. Pesquisar por prefixo
            4. Listar hóspedes (A-Z)
            5. Atualizar cadastro
            6. Remover cadastro
            7. Voltar ao Menu Principal
            """.trimIndent()
        )
        print("Escolha uma opção: ")

        when (readln().toIntOrNull()) {
            1 -> {
                if (listaHospedes.size >= 15) {
                    println("Máximo de cadastros atingido")
                } else {
                    print("Nome do hóspede: ")
                    val nome = readln().trim()

                    if (nome.isBlank()) {
                        println("Valor inválido.")
                    } else if (listaHospedes.any { it.nome.equals(nome, ignoreCase = true) }) {
                        println("Hóspede já cadastrado")
                    } else {
                        val marcaReg = "Hóspede nº %d".format(contadorOrdem++)
                        listaHospedes.add(Hospede(nome, marcaReg))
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
                    println("Hóspede não encontrado")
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
                    println("\n--- [Lista de Hóspedes (A-Z)] ---")
                    listaHospedes.sortedBy { it.nome.lowercase() }.forEachIndexed { i, h ->
                        println("[%d] %s (%s)".format(i + 1, h.nome, h.registro))
                    }
                }
            }
            5 -> {
                if (listaHospedes.isEmpty()) {
                    println("Não há hóspedes para atualizar.")
                } else {
                    println("\n--- [Atualizar Cadastro] ---")
                    val ordenada = listaHospedes.sortedBy { it.nome.lowercase() }
                    ordenada.forEachIndexed { i, h -> println("[%d] %s".format(i + 1, h.nome)) }

                    print("Digite o número do hóspede que deseja atualizar: ")
                    val indice = readln().toIntOrNull()

                    if (indice != null && indice in 1..ordenada.size) {
                        val hospede = ordenada[indice - 1]
                        print("Novo nome: ")
                        val novoNome = readln().trim()

                        if (novoNome.isBlank()) {
                            println("Nome inválido.")
                        } else if (listaHospedes.any { it !== hospede && it.nome.equals(novoNome, ignoreCase = true) }) {
                            println("Hóspede já cadastrado")
                        } else {
                            hospede.nome = novoNome
                            println("Operação realizada com sucesso")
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
                    println("\n--- [Remover Cadastro] ---")
                    val ordenada = listaHospedes.sortedBy { it.nome.lowercase() }
                    ordenada.forEachIndexed { i, h -> println("[%d] %s".format(i + 1, h.nome)) }

                    print("Digite o número do hóspede que deseja remover: ")
                    val indice = readln().toIntOrNull()

                    if (indice != null && indice in 1..ordenada.size) {
                        listaHospedes.remove(ordenada[indice - 1])
                        println("Operação realizada com sucesso")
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

// ===================== EVENTOS =====================
fun eventos(): Double {
    // Parte A - Capacidade e seleção de auditório
    println("\nEventos")
    print("Informe o número de convidados: ")
    val convidados = readln().toIntOrNull() ?: 0

    if (convidados <= 0 || convidados > 350) {
        println("Número de convidados inválido.")
        return 0.0
    }

    println("Número de convidados válido.")
    val auditorio: String
    var cadeirasAdicionais = 0

    if (convidados <= 220) {
        auditorio = "Salão Morcego"
        if (convidados > 150) {
            cadeirasAdicionais = convidados - 150
            println("Auditório selecionado: $auditorio ($cadeirasAdicionais cadeiras adicionais)")
        } else {
            println("Auditório selecionado: $auditorio")
        }
    } else {
        auditorio = "Salão Drácula"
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
        return 0.0
    }

    print("Informe o horário inicial do evento (07 a 23): ")
    val horaInicio = readln().toIntOrNull() ?: -1

    print("Informe a duração do evento em horas (1 a 12): ")
    val duracao = readln().toIntOrNull() ?: -1

    if (duracao !in 1..12) {
        println("Duração inválida. O evento deve durar de 1 a 12 horas.")
        return 0.0
    }

    val horaFim = horaInicio + duracao

    if (dia in diasUteis && (horaInicio < 7 || horaFim > 23)) {
        println("Auditório indisponível. Para dias úteis, o evento deve iniciar a partir das 07h e encerrar até às 23h.")
        return 0.0
    } else if (dia in fimDeSemana && (horaInicio < 7 || horaFim > 15)) {
        println("Auditório indisponível. Para fins de semana, o evento deve iniciar a partir das 07h e encerrar até às 15h.")
        return 0.0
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
    println("\n----------------------------------------------------")
    println("  Relatório do Evento  ")
    println("Auditório: %s".format(if (cadeirasAdicionais > 0) "$auditorio ($cadeirasAdicionais cadeiras adicionais)" else auditorio))
    println("Empresa: %s".format(nomeEmpresa))
    println("Data/Hora: %s das %dhs às %dhs".format(dia, horaInicio, horaFim))
    println("Convidados: %d | Duração: %d horas".format(convidados, duracao))
    println("Garçons necessários: %d".format(totalGarcons))
    println("---------------------------------------------------")
    println("Custo com garçons: R$ %.2f".format(custoGarcons))
    println("Buffet - Café: %.1f L | Água: %.1f L | Salgados: %d un".format(quantidadeCafe, quantidadeAgua, quantidadeSalgados))
    println("Custo do buffet: R$ %.2f".format(custoBuffet))
    println("---------------------------------------------------")
    println("Total do Evento: R$ %.2f".format(totalGeral))
    println("----------------------------------------------------")

    return if (lerSimNao("Confirmar reserva? (S/N): ")) {
        quantidadeEventos++
        receitaEventos += totalGeral
        println("Reserva efetuada com sucesso.")
        totalGeral
    } else {
        println("Reserva não efetuada.")
        0.0
    }
}

// ===================== AR-CONDICIONADO =====================
fun arCondicionado() {
    var empresaBarata = ""
    var menorValor = Double.MAX_VALUE
    var empresaCara = ""
    var maiorValor = 0.0

    var totalEmpresas = 0
    var continuar = true

    println("\nAr-Condicionado - Comparativo Técnico")

    while (continuar) {
        println("\nCadastro de Empresa")
        print("Nome da empresa: ")
        val nomeEmpresa = readln().trim()

        print("Valor por aparelho (R$): ")
        val valorPorAparelho = readln().toDoubleOrNull() ?: 0.0

        print("Quantidade de aparelhos: ")
        val qtdAparelho = readln().toIntOrNull() ?: 0

        print("Percentual de desconto (%): ")
        val percentualDesconto = readln().toDoubleOrNull() ?: 0.0

        print("Quantidade mínima para desconto: ")
        val qtdMinima = readln().toIntOrNull() ?: 0

        print("Valor fixo de deslocamento (R$): ")
        val deslocamento = readln().toDoubleOrNull() ?: 0.0

        val valorTotal = calcularOrcamento(valorPorAparelho, qtdAparelho, percentualDesconto, qtdMinima, deslocamento)
        totalEmpresas++

        if (valorTotal > maiorValor || totalEmpresas == 1) {
            maiorValor = valorTotal
            empresaCara = nomeEmpresa
        }
        if (valorTotal < menorValor) {
            menorValor = valorTotal
            empresaBarata = nomeEmpresa
        }

        println("O serviço de %s custará R$ %.2f".format(nomeEmpresa, valorTotal))

        continuar = lerSimNao("\nDeseja informar novos dados? (S/N): ")

        if (!continuar && totalEmpresas < 2) {
            println("\nÉ necessário informar ao menos duas empresas para exibir o comparativo final.")
            continuar = true
        }
    }

    val diferencaPercentual = ((maiorValor - menorValor) / menorValor) * 100

    println("\n----------------- Resumo Final -----------------")
    println("O orçamento de menor valor é o de %s por R$ %.2f".format(empresaBarata, menorValor))
    println("O orçamento de maior valor é o de %s por R$ %.2f".format(empresaCara, maiorValor))
    println("A diferença percentual entre melhor e pior proposta é de %.2f%%".format(diferencaPercentual))
    println("------------------------------------------------")
}

fun calcularOrcamento(
    valorAparelho: Double,
    quantidade: Int,
    percentualDesconto: Double,
    qtdMinimo: Int,
    deslocamento: Double
): Double {
    val brutoTotal = valorAparelho * quantidade
    val desconto = if (quantidade >= qtdMinimo) brutoTotal * (percentualDesconto / 100.0) else 0.0
    return brutoTotal - desconto + deslocamento
}

// ===================== ABASTECIMENTO =====================
fun escolherCombustivel(alcool: Double, gasolina: Double): Pair<String, Double> =
    // Álcool compensa se custar até 70% do preço da gasolina
    if (alcool <= gasolina * 0.70) "Álcool" to alcool else "Gasolina" to gasolina

fun abastecimento() {
    println("\nAbastecimento")

    println("--- Posto Lua Cheia ---")
    print("Preço do Álcool: ")
    val alcoolLua = readln().toDoubleOrNull() ?: 0.0
    print("Preço da Gasolina: ")
    val gasolinaLua = readln().toDoubleOrNull() ?: 0.0

    println("\n--- Posto Van Helsing Petrol ---")
    print("Preço do Álcool: ")
    val alcoolHelsing = readln().toDoubleOrNull() ?: 0.0
    print("Preço da Gasolina: ")
    val gasolinaHelsing = readln().toDoubleOrNull() ?: 0.0

    val litrosTanque = 42

    val (combLua, precoLua) = escolherCombustivel(alcoolLua, gasolinaLua)
    val (combHelsing, precoHelsing) = escolherCombustivel(alcoolHelsing, gasolinaHelsing)

    val totalLua = precoLua * litrosTanque
    val totalHelsing = precoHelsing * litrosTanque

    println("\nLua Cheia: melhor opção = %s | Total (42L) = R$ %.2f".format(combLua, totalLua))
    println("Van Helsing Petrol: melhor opção = %s | Total (42L) = R$ %.2f".format(combHelsing, totalHelsing))

    val melhorPosto: String
    val melhorCombustivel: String
    if (totalLua <= totalHelsing) {
        melhorPosto = "Lua Cheia"
        melhorCombustivel = combLua.lowercase()
    } else {
        melhorPosto = "Van Helsing Petrol"
        melhorCombustivel = combHelsing.lowercase()
    }

    println("\n%s, é mais barato abastecer com %s no posto %s.".format(nomeUsuario, melhorCombustivel, melhorPosto))
}

// ===================== RELATÓRIO OPERACIONAL =====================
fun relatorioOperacional() {
    val ocupados = contarQuartosOcupados()
    val taxaOcupacao = (ocupados.toDouble() / TOTAL_QUARTOS) * 100
    val receitaTotalGeral = receitaHospedagem + receitaEventos

    println("\n-------- RELATÓRIO OPERACIONAL DO ${NOME_HOTEL.uppercase()} --------")
    println("Total de reservas de quartos confirmadas: $totalReservasConfirmadas")
    println("Taxa de ocupação atual: %.2f%% (%d/%d quartos)".format(taxaOcupacao, ocupados, TOTAL_QUARTOS))
    println("Quantidade de hóspedes cadastrados: ${listaHospedes.size}")
    println("Quantidade de eventos confirmados: $quantidadeEventos")
    println("----------------------------------------------")
    println("RECEITA ACUMULADA")
    println("----------------------------------------------")
    println("Hospedagem: R$ %.2f".format(receitaHospedagem))
    println("Eventos:    R$ %.2f".format(receitaEventos))
    println("----------------------------------------------")
    println("Total geral: R$ %.2f".format(receitaTotalGeral))
}

// S
// Retorna true se o usuário confirmou a saída
fun sairHotel(): Boolean {
    print("Você deseja sair? (S/N): ")
    val resposta = readln().trim().uppercase()

    return if (resposta == "S" || resposta == "SIM") {
        println("Muito obrigado e até logo! Volte sempre ao $NOME_HOTEL! 🧛")
        true
    } else {
        println("Voltando ao menu principal...")
        false
    }
}