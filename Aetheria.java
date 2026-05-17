import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Aetheria {

    static Scanner scanner = new Scanner(System.in, "UTF-8");
    static Random random = new Random();

    // ==========================================
    //       CLASSES DE ITENS E INVENTÁRIO
    // ==========================================
    
    abstract static class Item {
        String nome;
        String descricao;

        public Item(String nome, String descricao) {
            this.nome = nome;
            this.descricao = descricao;
        }

        public abstract void usar(Jogador jogador);
    }

    static class Arma extends Item {
        int danoBonus;

        public Arma(String nome, String descricao, int danoBonus) {
            super(nome, descricao);
            this.danoBonus = danoBonus;
        }

        @Override
        public void usar(Jogador jogador) {
            jogador.armaEquipada = this;
            System.out.println("\n>>> Você equipou a arma: " + this.nome + " (+" + this.danoBonus + " Dano)");
        }
    }

    static class Armadura extends Item {
        int defesaBonus;

        public Armadura(String nome, String descricao, int defesaBonus) {
            super(nome, descricao);
            this.defesaBonus = defesaBonus;
        }

        @Override
        public void usar(Jogador jogador) {
            jogador.armaduraEquipada = this;
            System.out.println("\n>>> Você equipou a armadura: " + this.nome + " (+" + this.defesaBonus + " Defesa)");
        }
    }

    static class Consumivel extends Item {
        int cura;

        public Consumivel(String nome, String descricao, int cura) {
            super(nome, descricao);
            this.cura = cura;
        }

        @Override
        public void usar(Jogador jogador) {
            if (cura > 0) {
                jogador.hp += cura;
                if (jogador.hp > jogador.maxHp) jogador.hp = jogador.maxHp;
                System.out.println("\n>>> Você usou " + this.nome + " e recuperou " + cura + " HP! (HP Atual: " + jogador.hp + ")");
            } else {
                System.out.println("\n>>> Você segurou o item " + this.nome + ".");
            }
            jogador.inventario.remove(this); 
        }
    }

    // ==========================================
    //          CLASSES DE PERSONAGENS
    // ==========================================

    abstract static class Personagem {
        String nome;
        int hp;
        int maxHp;
        int FOR, INT, DES, MAG;

        public Personagem(String nome, int hp, int FOR, int INT, int DES, int MAG) {
            this.nome = nome;
            this.maxHp = hp;
            this.hp = hp;
            this.FOR = FOR;
            this.INT = INT;
            this.DES = DES;
            this.MAG = MAG;
        }

        public boolean estaVivo() {
            return hp > 0;
        }

        public void receberDano(int dano) {
            hp -= dano;
            if (hp < 0) hp = 0;
        }
    }

    static class Jogador extends Personagem {
        String classe;
        int sucata; 
        boolean sabePontoFracoPeludo = false; 
        List<Item> inventario = new ArrayList<>();
        Arma armaEquipada = null;
        Armadura armaduraEquipada = null;

        public Jogador(String nome, String classe, int FOR, int INT, int DES, int MAG) {
            super(nome, 100, FOR, INT, DES, MAG);
            this.classe = classe;
            this.sucata = 0;
        }

        public int calcularDefesa() {
            int defesaBase = 10 + DES;
            if (armaduraEquipada != null) {
                defesaBase += armaduraEquipada.defesaBonus;
            }
            return defesaBase;
        }

        public void adicionarItem(Item item) {
            inventario.add(item);
            System.out.println("\n>>> Você recebeu: [" + item.nome + "]");
        }

        public void abrirInventario() {
            while (true) {
                System.out.println("\n=== SEU INVENTÁRIO ===");
                System.out.println("Sucatas (Moeda): " + sucata);
                System.out.println("Arma Equipada: " + (armaEquipada != null ? armaEquipada.nome : "Nenhuma"));
                System.out.println("Armadura Equipada: " + (armaduraEquipada != null ? armaduraEquipada.nome : "Nenhuma"));
                System.out.println("HP Atual: " + hp + "/" + maxHp);
                System.out.println("----------------------");
                
                if (inventario.isEmpty()) {
                    System.out.println("Sua mochila está vazia.");
                    pausar(1000);
                    return;
                }

                for (int i = 0; i < inventario.size(); i++) {
                    System.out.println((i + 1) + ". " + inventario.get(i).nome + " - " + inventario.get(i).descricao);
                }
                System.out.println("0. Voltar");
                System.out.print("Escolha um item para usar/equipar: ");
                
                int escolha = lerInteiro();
                if (escolha == 0) {
                    break;
                } else if (escolha > 0 && escolha <= inventario.size()) {
                    Item selecionado = inventario.get(escolha - 1);
                    selecionado.usar(this);
                    pausar(1000);
                } else {
                    System.out.println("Opção inválida.");
                }
            }
        }
    }

    static class Inimigo extends Personagem {
        String descricaoAtaque;
        int defesaBase;

        public Inimigo(String nome, int hp, int FOR, int DES, int defesaBase, String descricaoAtaque) {
            super(nome, hp, FOR, 0, DES, 0);
            this.defesaBase = defesaBase;
            this.descricaoAtaque = descricaoAtaque;
        }
    }

    // ==========================================
    //          MÉTODOS AUXILIARES E COMBATE
    // ==========================================

    public static int lerInteiro() {
        while (!scanner.hasNextInt()) {
            System.out.print("Por favor, digite um número válido: ");
            scanner.next();
        }
        int valor = scanner.nextInt();
        scanner.nextLine();
        return valor;
    }

    public static int lerInteiroEntre(int min, int max) {
        int valor;
        do {
            valor = lerInteiro();
            if (valor < min || valor > max) {
                System.out.print("Opção inválida. Escolha um número entre " + min + " e " + max + ": ");
            }
        } while (valor < min || valor > max);
        return valor;
    }

    public static int rolarDado(int faces, String motivo) {
        System.out.print("  [Rolando d" + faces + " para " + motivo + "...] ");
        try { Thread.sleep(800); } catch (InterruptedException e) {}
        int resultado = random.nextInt(faces) + 1;
        System.out.println("Resultado: " + resultado);
        return resultado;
    }

    public static void pausar(int milisegundos) {
        System.out.println("\n[Pressione ENTER para continuar...]");
        scanner.nextLine();
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void combate(Jogador jogador, Inimigo inimigo) {
        System.out.println("\n!!! INÍCIO DE COMBATE: " + inimigo.nome + " !!!");
        
        while (jogador.estaVivo() && inimigo.estaVivo()) {
            System.out.println("\n--------------------------------");
            System.out.println("Seu HP: " + jogador.hp + "/" + jogador.maxHp + " | CA (Defesa): " + jogador.calcularDefesa());
            System.out.println(inimigo.nome + " HP: " + inimigo.hp + " | CA: " + inimigo.defesaBase);
            System.out.println("\n1. Ataque Físico (1d20 + Força)");
            System.out.println("2. Golpe Purificador Mágico (1d20 + Magia)");
            System.out.println("3. Usar Item do Inventário");
            System.out.print("Sua ação: ");
            
            int acao = lerInteiroEntre(1, 3);
            
            switch (acao) {
                case 1 -> {
                        System.out.println("\n--- Teste de iniciativa ---");
                        int dadoInicicativa = rolarDado(20, "Iniciativa");
                        int iniciativa = dadoInicicativa + jogador.DES;
                        System.out.println("  -> Total da Iniciativa: " + dadoInicicativa + " (d20) + " + jogador.DES + " (DES) = " + iniciativa);
                        if (iniciativa >= 10){
                            System.out.println("\n--- Seu Ataque Físico ---");
                            int d20 = rolarDado(20, "Acerto Físico");
                            int ataqueTotal = d20 + jogador.FOR;
                            System.out.println("  -> Total Acerto: " + d20 + " (d20) + " + jogador.FOR + " (FOR) = " + ataqueTotal + " vs CA " + inimigo.defesaBase);
                            if (d20 == 20 || ataqueTotal >= inimigo.defesaBase) {
                                int d6 = rolarDado(6, "Dano da Arma");
                                int bonusArma = (jogador.armaEquipada != null) ? jogador.armaEquipada.danoBonus : 0;
                                int dano = d6 + jogador.FOR + bonusArma;
                                if (d20 == 20) {
                                    System.out.println("  !!! ACERTO CRÍTICO !!!"); 
                                    dano += 6;
                                }
                                inimigo.receberDano(dano);
                                System.out.println("  >>> Você desferiu um golpe físico e causou " + dano + " de dano!");
                            } else {
                                System.out.println("  >>> Errou! O seu ataque resvalou na defesa do inimigo.");
                            }
                    }else {
                        System.out.println("  >>> Você não passou no teste de iniciativa.");
                        System.out.println("  >>> Você não atacou!");
                    }
                }
                case 2 -> {
                    System.out.println("\n--- Teste de iniciativa ---");
                    int dadoInicicativa = rolarDado(20, "Iniciativa");
                    int iniciativa = dadoInicicativa + jogador.DES;
                    System.out.println("  -> Total da Iniciativa: " + dadoInicicativa + " (d20) + " + jogador.DES + " (DES) = " + iniciativa);
                    if (iniciativa >= 10){
                        System.out.println("\n--- Seu Golpe Purificador Mágico ---");
                        int d20 = rolarDado(20, "Acerto Mágico");
                        int ataqueTotal = d20 + jogador.MAG;
                        int caAlvo = inimigo.defesaBase - 2;
                        System.out.println("  -> Total Acerto: " + d20 + " (d20) + " + jogador.MAG + " (MAG) = " + ataqueTotal + " vs CA Alvo " + caAlvo);
                        if (d20 == 20 || ataqueTotal >= caAlvo) {
                            int d8 = rolarDado(8, "Dano Mágico");
                            int dano = d8 + (jogador.MAG * 2);
                            if (d20 == 20) {
                                System.out.println("  !!! CRÍTICO MÁGICO !!!");
                                dano += 8;
                            }
                            inimigo.receberDano(dano);
                            System.out.println("  >>> O seu feitiço causou " + dano + " de dano mágico!");
                        } else {
                            System.out.println("  >>> A magia dissipou-se antes de atingir o alvo.");
                        }
                    }else {
                        System.out.println("  >>> Você não passou no teste de iniciativa.");
                        System.out.println("  >>> Você não atacou!");
                    }
                }
                case 3 -> jogador.abrirInventario();
                default -> {
                }
            }

            if (!inimigo.estaVivo()) {
                System.out.println("\nVocê derrotou o " + inimigo.nome + "!");
                break;
            }

            System.out.println("\nTurno do Inimigo...");
            try { Thread.sleep(1000); } catch (InterruptedException e) {}

            System.out.println("\n--- Teste de iniciativa ---");
            int dadoInicicativa = rolarDado(20, "Iniciativa");
            int iniciativa = dadoInicicativa + jogador.DES;
            System.out.println("  -> Total da Iniciativa: " + dadoInicicativa + " (d20) + " + jogador.DES + " (DES) = " + iniciativa);
            if (iniciativa >= 10){
                int d20Inimigo = rolarDado(20, "Ataque do Inimigo");
                int ataqueInimigoTotal = d20Inimigo + inimigo.FOR;
                int defesaJogador = jogador.calcularDefesa();
                
                System.out.println("  -> Acerto Inimigo: " + d20Inimigo + " (d20) + " + inimigo.FOR + " (FOR) = " + ataqueInimigoTotal + " vs Sua CA " + defesaJogador);
                
                if (d20Inimigo == 20 || ataqueInimigoTotal >= defesaJogador) {
                    int danoInimigoDado = rolarDado(6, "Dano do Inimigo");
                    int danoRecebido = danoInimigoDado + (inimigo.FOR / 2);
                    if (d20Inimigo == 20) {
                        System.out.println("  !!! O INIMIGO ACERTOU UM GOLPE CRÍTICO !!!");
                        danoRecebido += 6;
                    }
                    jogador.receberDano(danoRecebido);
                    System.out.println("  >>> O inimigo " + inimigo.descricaoAtaque + " e causou " + danoRecebido + " de dano!");
                } else {
                    System.out.println("  >>> Você conseguiu desviar agilmente do ataque!");
                }
            }else {
                System.out.println("  >>>" + inimigo.nome + " não passou no teste de iniciativa.");
                System.out.println("  >>> Não acertou o ataque!");
            }
            if (!jogador.estaVivo()) {
                System.out.println("\nA sua visão escurece... A poluição consumiu a sua vida.");
                System.out.println("--- GAME OVER ---");
                break;
            }
        }
    }

    // ==========================================
    //         FLUXO PRINCIPAL DO JOGO
    // ==========================================

    public static void main(String[] args) {
        exibirSelecaoPersonagem();
        Jogador jogador = criacaoDePersonagem();

        System.out.println("\nDeseja abrir o inventário antes de iniciar a jornada?");
        System.out.println("1 - Sim\n2 - Não");
        if (lerInteiroEntre(1, 2) == 1) {
            jogador.abrirInventario();
        }

        exibirPrologo(jogador);
        encontroMestreCelio(jogador);
        exibirLoreVOIDCorp(jogador);
        
        encontroSentinelas(jogador);
        if(!jogador.estaVivo()) return;

        encontroBeto(jogador);
        
        bossRatoMutante(jogador);
        if(!jogador.estaVivo()) return;

        encontroLara(jogador);
        
        minigameValvula(jogador);
        if(!jogador.estaVivo()) return;

        bossSmogadon(jogador);
    }

    public static void exibirSelecaoPersonagem() {
        System.out.println("==================================================");
        System.out.println("              ESCOLHA SEU PERSONAGEM              ");
        System.out.println("==================================================");
        System.out.println("\n[1 - Ativista (Paladino)]: Resistência/Defesa - Itens iniciais: Estandarte da Esperança (aumenta a defesa)");
        System.out.println("[2 - Lutador de MMA (Guerreiro)]: Força/Brutalidade - Itens iniciais: Bandagens de Fibra de Caborno (Aumenta o dano crítico)");
        System.out.println("[3 - Químico (Mago)]:  Mana/Energia - Frasco de Reagente Instável (transforma em vapor ou nuvem de cura)");
    }

    static Jogador criacaoDePersonagem() {
        System.out.print("\nSua escolha de classe (1-3): ");
        int classeEscolhida = lerInteiroEntre(1, 3);

        String classeAtual = "";
        String nome = "";
        int pontos = 10;
        int FOR = 1, INT = 1, DES = 1, MAG = 1;
        
        Item itemInicial = null;
        Consumivel itemCuraBasico = new Consumivel("Curativo Velho", "Recupera 20 HP", 20);

        System.out.println("\nQual nome deseja dar para o seu personagem:");
        nome = scanner.nextLine();
        System.out.println("\n[Atributos]| Força | Inteligência | Destreza | Magia |");

        switch (classeEscolhida) {
            case 1 -> {
                classeAtual = "Ativista"; 
                itemInicial = new Armadura("Estandarte da Esperança", "aumenta a defesa", 5);
            }
            case 2 -> {
                classeAtual = "Lutador de MMA"; 
                itemInicial = new Arma("Bandagens de Fibra de Caborno", "Aumenta o dano crítico", 8);
            }
            case 3 -> {
                classeAtual = "Químico"; 
                itemInicial = new Consumivel("Frasco de Reagente Instável", "transforma em vapor ou nuvem de cura", 50);
            }
        }

        while (pontos > 0) {
            System.out.println("\nPontos restantes: " + pontos);
            System.out.print("Quantos pontos adicionar em Força? (Atual: " + FOR + "): ");
            int add = Math.min(pontos, lerInteiro());
            FOR += add; pontos -= add; if(pontos == 0) break;

            System.out.print("Quantos pontos adicionar em Inteligência? (Atual: " + INT + "): ");
            add = Math.min(pontos, lerInteiro());
            INT += add; pontos -= add; if(pontos == 0) break;

            System.out.print("Quantos pontos adicionar em Destreza? (Atual: " + DES + "): ");
            add = Math.min(pontos, lerInteiro());
            DES += add; pontos -= add; if(pontos == 0) break;

            System.out.print("Quantos pontos adicionar em Magia? (Atual: " + MAG + "): ");
            add = Math.min(pontos, lerInteiro());
            MAG += add; pontos -= add;
        }

        Jogador novoJogador = new Jogador(nome, classeAtual, FOR, INT, DES, MAG);
        
        novoJogador.adicionarItem(itemInicial);
        novoJogador.adicionarItem(itemCuraBasico);
        if(itemInicial instanceof Armadura) ((Armadura)itemInicial).usar(novoJogador);
        if(itemInicial instanceof Arma) ((Arma)itemInicial).usar(novoJogador);
        
        pausar(1000);
        return novoJogador;
    }

    public static void exibirPrologo(Jogador jogador) {
        System.out.println("\n==================================================");
        System.out.println("       PRÓLOGO: O ÚLTIMO SUSPIRO DE AETHERIA      ");
        System.out.println("==================================================");
        System.out.println("O céu de Aetheria não é mais azul; é uma tapeçaria de cinza industrial e tons de cobre oxidado. \nDo lado de fora das cúpulas de vidro, as chaminés da VOIDCorp rugem sem descanso, lançando uma névoa ácida que dissolve as cores do mundo.");
        System.out.println("Ao cruzar a porta de vidro reforçado, o som das máquinas lá fora torna-se um zumbido distante. \nO silêncio aqui dentro é pesado, interrompido apenas pelo gotejar rítmico de um sistema de irrigação que luta para sobreviver. \nMas o cheiro mudou. O perfume de terra molhada agora carrega um traço acre, um odor de decomposição química que não deveria estar ali.");
        System.out.println("Seu coração acelera. Você apressa o passo, desviando das samambaias murchas até chegar ao centro do domo. \nLá, onde a luz do sol poente tenta atravessar a fuligem do teto, a silhueta curvada de seu mentor aguarda.");
        pausar(1000);
    }

    public static void encontroMestreCelio(Jogador jogador) {
        System.out.println("\n==================================================");
        System.out.println("               O REFÚGIO DE VIDRO                 ");
        System.out.println("==================================================");
        System.out.println("\nO ar da estufa é úmido, mas limpo. Mestre Célio tosse secamente enquanto examina uma folha amarelada da grande Árvore Ancestral.");
        System.out.println("\n[" + jogador.nome + "]: Aproxima-se da raiz da árvore.");
        System.out.println("\n[Mestre Célio]: (Voz rouca e cansada) \"Você sente, não é? A seiva dela está engrossando. \nO veneno da VOIDCorp finalmente alcançou os lençóis freáticos mais profundos. Não temos muito tempo.\"");
        
        System.out.println("\nEscolhas de Diálogo do Jogador: ");
        System.out.println("[1 - Ideologia]: \"Enquanto eu estiver de pé, este refúgio não cairá. O senhor cuido do passado, deixe-me cuidar do futuro. Diga-me o que é necessário para purificar as raízes.\"");
        System.out.println("[2 - Inteligência]: \"A VOIDCorp despeja cloreto e metais pesados. Se eu fechar as válvulas do setor 4, a pressão da água limpa pode empurrar o lodo de volta?\"");
        System.out.println("[3 - Alquimia]: \"A viscosidade da seiva indica uma contaminação por polímeros sintéticos. \n                 Se eu canalizar a energia residual dos geradores para o fechamento da válvula 4, posso neutralizar a toxicidade da água a tempo?\"");
        System.out.println("[4 - Intimidação]: \"A VOIDCorp acha que pode sufocar a vida sem levar o troco? Vou descer até a fábrica e transform todo aquele metal em sucata antes que a última folha caia.\"");
        
        System.out.print("\nSua escolha: ");
        lerInteiroEntre(1, 4);

        pausar(1000);
    }

    public static void exibirLoreVOIDCorp(Jogador jogador) {
        System.out.println("\n==================================================");
        System.out.println("             A ASCENSÃO DA VOIDCORP               ");
        System.out.println("==================================================");
        System.out.println("\nA VOIDCorp nem sempre foi uma tirana inescrupulosa, ela nasceu com Plus Life, uma startup de biotecnologia fundada por Quentin Quantum. \nO objetivo inicial da Plus Life era nobre, eles queriam usar os cristais de energia para acelerar o crescimento das plantas, já que o mundo tinha entrado emergência climática severa e permanente. \nEles foram os primeiros a construir as cúpulas de vidro com a ajuda dos Druidas, originalmente projetadas para serem oásis públicos.");
        System.out.println("Durante as perfurações das minas, a Plus Life descobriu um mineral líquido viscoso e altamente energético, porém extremamente instável: o Vácuo (Void). \nQuentin Quantum viu o potencial do Vácuo e decidiu usá-lo no lugar dos cristais de energia. \nA empresa foi rebatizada de VOIDCorp e abandonou o setor vida para focar em eficiência e lucros.");
        System.out.println("A VOIDCorp desenvolveu uma filosofia interna, eles acreditavam que a biologia é falha, plantas morrem, a água evapora e a evolução demora demais. \nCom isso eles ciaram um novo objetivo: torna a natureza sintética e mais poderosa. Chega de depender dos ciclos climáticos, agora a VOIDCorp irá ditar as regras.");
        System.out.println("\n\"Por que esperar a chuva, se podemos fabricar tudo que quisermos.\" - Lema interno da VOIDCorp.");
        pausar(1000);
        System.out.println("\n--- O Ápice da VOID ---");
        System.out.println("No auge de seu poder a VOIDCorp não apenas dominava a economia, ela também reconstruiu a geografia e a natureza. \nA sede da corporação elevava-se acima das nuvens de fuligem. \nLá, o ar era limpo, era enriquecido com partículas de oxigênio sintético que faziam os executivos se sentirem eternamente jovens.");
        System.out.println("Quentin Quantum não era mais apenas CEO da VOIDCorp, ele era o arquiteto do Éden 2.0. \nSob seu comando a VOIDCorp lançou o projeto Gêneses Sintética, uma árvore criada com o vácuo que tinha o objetivo de substituir a árvore ancestral, \nela seria capaz de gerar energia infinita e controlar o clima de toda Aetheria por meio de uma rede de satélites.");
        pausar(1000);
        System.out.println("\n--- A Ruptura da VOIDCorp ---");
        System.out.println("O grande desastre aconteceu durante a cerimônia de ativação da rede de satélites. \nQuentin acreditava que o Vácuo era apenas um combustível, mas ele descobriu da pior forma, que o mineral líquido tinha uma forma de consciência.");
        System.out.println("Ao tentar bombear o vácuo para o coração da rede de satélites, \no vácuo começou a se mexer dentro dos selos de contenção, quanto mais Quentin Quantum tentava conter o vácuo mas ele se mexia, então depois de muitas tentativas o vácuo superou os limites dos selos de contenção e explodiu pela cidade toda. \nCom a explosão o vácuo aproveitou a oportunidade para se espalhar pela cidade, tudo que ele tocava se desfazia. Paredes de aço tornaram-se líquidas, e funcionários forma fundidos as máquinas, criando os primeiros seres tecnorgânicos.");
        System.out.println("O coração da rede de satélites estava cheio do vácuo, \no coração começou a absorver a cor e vida de tudo ao seu redor, foi nesse momento que o céu de Aetheria mudou de azul para aquele tom de cobre oxidado e cinza morto.");
        System.out.println("Dizem que Quentin Quantum foi o primeiro a ser consumido, outros dizem que ele se fundiu ao núcleo do vácuo e que até hoje opera os sistemas da VOIDCorp.");
        pausar(1000);
    }

    public static void encontroSentinelas(Jogador jogador) {
        System.out.println("\n==================================================");
        System.out.println("          A DESCIDA AO ABISMO METÁLICO            ");
        System.out.println("==================================================");
        System.out.println("\nApós o encontro com Mestre Célio, você atravessa a pesada porta dos fundos da estufa. \nO contraste é imediato: o cheiro de orvalho é substituído pelo odor pungente de enxofre e óleo queimado. \nÀ sua frente, uma escadaria de ferro enferrujado serpenteia para baixo, levando ao sistema de drenagem que alimenta a VOIDCorp.");
        System.out.println("Enquanto desce, o som das engrenagens da fábrica acima se torna um trovão constante. \nA umidade aqui embaixo não é de vida, mas de vazamentos. \nParedes de concreto descascado revelam canos que latejam como veias doentes, expelindo um lodo neon que brilha fracamente na escuridão.");
        System.out.println("Você entra em uma galeria larga onde a água atinge seus tornozelos. \nO som de metal arrastado para subitamente. À sua frente, três silhuetas emergem do lodo: são Sentinelas Tecnorgânicos. \nO que antes eram operários da VOIDCorp agora são massas de carne fundidas a pistões hidráulicos e cabos de fibra ótica que brilham em um roxo doentio.");
        System.out.println("Um deles, com uma serra circular acoplada ao braço direito, solta um chiado eletrônico que mistura um grito humano com interferência de rádio. \nEles cercam você. Não há para onde correr.");

        pausar(1000);

        Inimigo tecnorgânicos = new Inimigo(" Tecnorgânicos", 100, 3, 3, 8, "Ataca com Cauda de Chicote e Investida Terrosa");

        combate(jogador, tecnorgânicos);
        
        
        if (jogador.estaVivo()) {
            System.out.println("\nVocê revistou os restos metálicos dos Tecnorgânicos.");
            jogador.sucata += 25;
            System.out.println(">>> Você coletou 25 Sucatas! (Total de Sucatas: " + jogador.sucata + ")");
        }
        
        pausar(1000);
    }

    public static void encontroBeto(Jogador jogador) {
        System.out.println("\n==================================================");
        System.out.println("          INTERAÇÃO NOS ESGOTOS TÓXICOS           ");
        System.out.println("==================================================");
        System.out.println("\nAntes de chegar ao ninho do Rato Mutante, " + jogador.nome + " encontra uma figura encolhida perto de uma fogueira verde (feita de lixo radioativo).");
        System.out.println(" \nO brilho esmeralda da chama projeta sombras longas e distorcidas nas paredes do esgoto.");
        System.out.println("\n[Beto, o Sucateiro]: (Aponta uma chave de fenda tremendo) \"Q-quem está aí?! Fique longe da minha sucata! Eu achei primeiro!\"");
        
        System.out.println("\nComo você decide abordar o sucateiro?");
        System.out.println("[1 - Desarmar/Amigável]: \"Calma, amigo. Sou um " + jogador.classe + ". Não quero sua sucata, só preciso passar pelas galerias.\"");
        System.out.println("[2 - Intimidação/Força]: (Bate com " + jogador.armaduraEquipada + " no chão de metal fazendo um som ecoar pelo túnel) \"Sai do caminho, rato de esgoto, ou você será o próximo a ser reciclado!\"");
        System.out.println("[3 - Exploração/Perspicácia]: (Você observa as peças de metal ao redor de Beto e faz um comentário sobre a engenhosidade dele) :");
        System.out.println(" \"Essa máscara... você usou filtros de condensador de ar-condicionado da VOIDCorp, não foi? \nÉ uma engenharia impressionante para quem vive no lixo.\"");
        
        System.out.print("\nSua escolha: ");
        int acao = lerInteiroEntre(1, 3);

        switch (acao) {
            case 1 -> {
                System.out.println("\nBeto relaxa e compartilha informações cruciais sobre o \"Peludo\" (o Rato Mutante). \nVocê descobre que ataques frontais nos olhos cegos são o seu ponto fraco.");
                jogador.sabePontoFracoPeludo = true;
            }
            case 2 -> {
                System.out.println("\nVocê obtém um Filtro de Ar Reserva imediatamente, mas perde a chance de entender a mecânica da luta contra o chefe, pois Beto foge em pânico .");
                jogador.adicionarItem(new Armadura("Filtro de Ar Reserva", "Filtro de Ar Reserva", 2));
            }
            case 3 -> {
                System.out.println("\n[Beto, o Sucateiro]: (Abaixa a chave de fenda, pego de surpresa pelo elogio) \"Você... você notou? Ninguém nota as peças, só querem a sucata.");
                System.out.println(" \nSe você entende de mecânica de sobrevivência, sabe que as coisas aqui embaixo estão mudando. \nO ar está mais pesado perto do ninho.\"");
                System.out.println("\nBeto não foge e nem te dá um item pronto, mas ele oferece uma Troca Justa. \nEle se oferece usar a radiação de uma pedra que ira almentar sua vida");
                System.out.println("\nem troca de você \"limpar o caminho\" para ele poder coletar mais lixo no setor à frente.");
                jogador.maxHp += 20;
                jogador.hp += 20;
                System.out.println("\n[Beto, o Sucateiro:] Espere " + jogador.nome + ". Há algo que você precisa saber sobre o Peludo. Antes da explosão da VOIDCorp, Quentin Quantum mantinha laboratórios subterrâneos para testar a estabilidade do Vácuo líquido.");
                System.out.println("\nO \"Peludo\" era um rato de laboratório comum, mas extremamente inteligente, que vivia nas paredes da central de descarte. Ele não era");
                System.out.println("uma cobaia oficial; era um sobrevivente que se alimentava dos restos de ração enriquecida que caíam das bandejas. No dia do desastre, quando os selos de contenção estouraram, uma onda");
                System.out.println("de choque de Vácuo puro varreu as galerias inferiores. Enquanto os humanos foram fundidos às máquinas (criando os tecnorgânicos), o rato foi atingido por uma gota concentrada do mineral");
                System.out.println("líquido enquanto tentava fugir por um cano de drenagem. O Vácuo não o matou. \nO mineral, que possui uma forma de consciência sombria, buscou um hospedeiro biológico para entender a \"dor\".");
                System.out.println("O Peludo teve uma mutação lenta, começou com o crescimento dos ossos, foi tão rápido que rompeu a pele e no lugar cresceu protuberâncias de cobre e zinco. O vácuo bebeu a cor dos olhos do Peludo,");
                System.out.println("deixando o cego e com tudo isso veio o instinto feroz, ele perdeu medo dos humanos, e passou a ter ódio, começou a caçar os funcionários da VOIDCorp de desciam ao esgoto, devorando-os, inclusive suas");
                System.out.println("roupas e cartões de acesso.");
                jogador.sabePontoFracoPeludo = true;
            }
            default -> {
            }
        }
        pausar(1000);
    }

    public static void bossRatoMutante(Jogador jogador) {
        System.out.println("\n==================================================");
        System.out.println("            A LUTA: O PELUDO (RATO MUTANTE)       ");
        System.out.println("==================================================");
        System.out.println("\nApós se despedir de Beto, você entra em uma câmara circular onde o teto desabou. \nO som de algo roendo metal ecoa. Das sombras, surge o Peludo: um rato do tamanho de um urso, com falhas nos pelos, tumores brilhantes e olhos cobertos por uma catarata cinzenta.");
        
        if (jogador.classe.equals("Químico")){
            System.out.println("\n["+ jogador.nome +"]: Sua biologia foi reescrita por algo que não pertence a nossa realidade. Você não é um monstro, Peludo... você é uma ferida aberta no tecido da realidade.");
        }

        Inimigo peludo = new Inimigo(" O Peludo", 100, 4, 2, 12, "Ataca com Cauda de Chicote e Investida Terrosa");

        if (jogador.sabePontoFracoPeludo) {
            System.out.println("\n[Ponto Fraco Explorável]: Como você falou com Beto, você explora a cegueira do Peludo! (-4 de Defesa no Rato)");
            peludo.defesaBase -= 4;
        }
        pausar(1000);
        combate(jogador, peludo);

        if (jogador.estaVivo()) {
            System.out.println("\nVocê utiliza o Frasco para canalizar a energia da natureza. As raízes que tentavam crescer entre o concreto seguram as patas do monstro, permitindo que você desfira o golpe final ou o afaste com uma explosão de energia pura. \nO monstro foge para as profundezas, soltando uma Chave de Acesso da VOIDCorp que ele havia engolido.");
            jogador.adicionarItem(new Consumivel("Chave de Acesso da VOIDCorp", "Chave de Acesso da VOIDCorp", 0));
            
            
            jogador.sucata += 40;
            System.out.println("\nInvestigando a área onde o Peludo estava, você encontra uma reserva de sucatas!");
            System.out.println(">>> Você encontrou 40 Sucatas! (Total de Sucatas: " + jogador.sucata + ")");
        }
        pausar(1000);
    }

    public static void encontroLara(Jogador jogador) {
        System.out.println("\n--- O AR QUE QUEIMA ---");
        System.out.println("Com o caminho livre, você escala uma escada de serviço que leva à superfície. \nA tampa do bueiro é pesada e quente. Ao empurrá-la, você não encontra a floresta, mas um cenário de pesadelo cyberpunk.");
        System.out.println("O ar aqui fora é pior que no esgoto; ele arde. A fumaça da VOIDCorp é tão espessa que as luzes neon dos prédios parecem borrões de cores doentes. \nVocê está em um beco estreito, cercado por latas de lixo transbordando e cabos de fibra ótica que pendem como cipós eletrônicos. \nNo fim do beco, o brilho azul de uma tela revela sua próxima aliada.");

        System.out.println("\n==================================================");
        System.out.println("             O ENCONTRO E A ALIANÇA               ");
        System.out.println("==================================================");
        System.out.println("\nAo seguir pelo beco, você encontrou Lara escondida sob uma lona de camuflagem óptica. \nEla não usava um cajado, mas sim um deck cibernético.");

        if (jogador.classe.equals("Ativista")){
            System.out.println("\n[Lara]: Um cavalheiro de armadura brilhando no meio do esgoto? Achei que sua espécie estava extinta. \nO que um \"baluarte da justiça\" quer com esse bando de latas velhas?");
            System.out.println("\n[" + jogador.nome + "]: Justiça não floresce no lixo, Lara. \nVim pela Árvore Ancestral. O veneno precisa parar.");
            System.out.println("\n[Lara]: (Olha a chave de acesso) Com esse escudo e esse cartão, você é basicamente um tanque com passe livre. \nSe tiver disposto posso derrubar o sistema deles enquanto você luta pela Árvore.");
        } else if (jogador.classe.equals("Lutador de MMA")){
            System.out.println("\n[Lara]: Ei, peso-pesado! Cuidado onde pisa, meus sensores custam mais do que a sue Whey. \nVocê parece que atravessou uma parede... ou duas.");
            System.out.println("\n[" + jogador.nome + "]: atravessei o Peludo. Ele era duro, mas bati mais forte. Onde estão seus sensores?");
            System.out.println("\n[Lara]: (assovia vendo o cartão de acesso)Você jantou o Peludo no soco? Nada mal. \nIsso a agente pode usar para \"recalibrar\" as válvulas da VOIDCOrp");
        } else if (jogador.classe.equals("Químico")){
            System.out.println("\n[Lara]: \"Esse cheiro... ácido sulfúrico e reagentes de grau militar? Você cheira a laboratório clandestino, jogador. \nO que um mestre das misturas faz fora de uma capela de exaustão?\"");
            System.out.println("\n[" + jogador.nome + "]: \"Vim tratar uma patologia ambiental. A VOIDCorp é o vírus, eu sou o anticorpo.\"");
            System.out.println("\n[Lara]: \"Gostei da analogia. Se você conseguir manter a pressão química estável nos tubos enquanto eu injeto meu código, podemos causar uma overdose no sistema deles.\"");
        }

        System.out.println("\n--- O PLANO: SINCRONIA BIO-DIGITAL ---");
        System.out.println("\n[Lara entrega a você um Modem de Germinação]. \"O plano é simples, mas suicida. Você vai voltar para o esgoto e ir até a câmara da Válvula Mestra. \nInsira a chave e conecte este modem. Eu vou invadir a rede daqui. Quando a pressão subir, os canos vão tentar expulsar o vírus. \nVocê precisará usar suas habilidades para manter a válvula no lugar.\"");
        jogador.adicionarItem(new Consumivel("Modem de Germinação", "Item chave. Usar na Válvula Mestra", 0));
        
        pausar(1000);

        
        System.out.println("\n--- A Loja da Lara ---");
        System.out.println("\n[Lara]: \"Antes de irmos, gostaria de comprar alguma coisa da minha loja? O esgoto te rendeu alguma sucata, espero.\"");

        boolean naLoja = true;
        while (naLoja) {
            System.out.println("\n=== LOJA CLANDESTINA (Suas Sucatas: " + jogador.sucata + ") ===");
            System.out.println("1. Kit de Bandagem (Recupera 50 HP) - Preço: 15 sucatas");
            System.out.println("2. Kit de Cura (Recupera 75 HP) - Preço: 30 sucatas");
            System.out.println("3. Lança de Cristal de Seiva (+10 Dano) - Preço: 35 sucatas");
            System.out.println("4. Braçadeiras de Fusão do Vácuo (+10 Dano) - Preço: 35 sucatas");
            System.out.println("5. Borrifador Corrosivo (+10 Dano) - Preço: 35 sucatas");
            System.out.println("0. Sair da Loja");
            System.out.print("Sua escolha: ");
            
            int escolhaLoja = lerInteiroEntre(0, 4);
            
            if (escolhaLoja == 0) {
                naLoja = false;
                System.out.println("\n[Lara]: \"Certo, vamos focar no plano agora.\"");
            } else {
                int preco = 0;
                Item itemComprado = null;
                
                switch (escolhaLoja) {
                    case 1 -> { preco = 15; itemComprado = new Consumivel("Kit de Bangagem", "Recupera 50 HP", 50); }
                    case 2 -> { preco = 30; itemComprado = new Consumivel("Kit de Cura", "Recupera 75 HP", 75); }
                    case 3 -> { preco = 35; itemComprado = new Arma("Lança de Cristal de Seiva", "Uma haste de titânio enferrujado com uma ponta afiada de seiva petrificada que pulsa com energia pura. (+10 Dano)", 10); }
                    case 4 -> { preco = 35; itemComprado = new Arma("Braçadeiras de Fusão do Vácuo ", "Construídas com sobras de selos de contenção. Seus golpes distorcem a gravidade e o ar ao redor do alvo. (+10 Dano)", 10); }
                    case 5 -> { preco = 35; itemComprado = new Arma("Borrifador Corrosivo", "Um tanque de pesticida adaptado que agora esguicha um ácido concentrado capaz de derreter a armadura dos Sentinelas. (+10 Dano)", 10); }
                }
                
                if (jogador.sucata >= preco) {
                    jogador.sucata -= preco;
                    jogador.adicionarItem(itemComprado);
                    System.out.println(">> [Loja] Compra realizada com sucesso! Restam " + jogador.sucata + " sucatas.");
                    pausar(800);
                } else {
                    System.out.println(">> [Loja] Sucatas insuficientes! Você só tem " + jogador.sucata + " e precisa de " + preco + " sucatas.");
                    pausar(800);
                }
            }
        }
        System.out.println("\nDeseja abrir o inventário antes de Continuar a sua jornada?");
        System.out.println("1 - Sim\n2 - Não");
        if (lerInteiroEntre(1, 2) == 1) {
            jogador.abrirInventario();
        }
        
    }

    public static void minigameValvula(Jogador jogador) {
        System.out.println("\n==================================================");
        System.out.println("          A AÇÃO: O FECHAMENTO DA VÁLVULA         ");
        System.out.println("==================================================");
        System.out.println("\nDe volta ao esgoto, você segue em direção à câmara, ao chega nela você insere a chave no painel de aço. \nAs luzes vermelhas piscam.");
        System.out.println("\n[Lara (voz no rádio]): \"Estou dentro! Iniciando inversão de fluxo... 30%... 50%... \nCuidado, jogador! O sistema de defesa enviou Drones de Limpeza!\"");
        System.out.println("Os canos começam a vibrar violentamente e drones surgem dos dutos de ventilação.");
        
        System.out.println("\nO que você faz? ");
        System.out.println("[1 - Usar Química]: Lança um reagente instável no cano.");
        System.out.println("[2 - Usar Força]: Dá um soco no eixo de contenção travando à força.");
        System.out.println("[3 - Usar Determinação]: Usa o próprio corpo para travar a alavanca.");
        
        System.out.print("\nSua escolha (1-3): ");
        int acao = lerInteiroEntre(1, 3);
        
        if (acao == 3) {
            System.out.println("Resposta: Bônus de resistência evita dano de estilhaço");
        }

        System.out.println("\n[Lara]: \"90%... QUASE LÁ! SEGURA!\"");
        System.out.println("\nCom um grito de esforço, você gira a alavanca final. O som de sucção é ensurdecedor. \nO lodo roxo que inundava o chão é sugado de volta pelos canos com uma força violenta. Um silêncio súbito cai sobre o esgoto, interrompido apenas pelo som de água limpa (ou menos suja) começando a pingar.");
        System.out.println("\n[Lara]: \"Conseguimos! O Setor 4 está isolado. O lodo está voltando direto para os depósitos centrais da fábrica. \nEles vão ter um belo prejuízo amanhã.\"");
        
        System.out.println("\nVocê retorna ao beco. Lara está fechando o laptop, com um sorriso raro no rosto.");
        System.out.println("\n[Lara]: \"Você mandou bem, " + jogador.nome + ". Mas não comemore ainda. A VOIDCorp já sabe que alguém mexeu no Setor 4. \nO sistema de segurança total foi ativado. O único lugar onde eles não podem te alcançar é acima da fumaça... no telhado.\"");
        System.out.println("\n[Lara]: \"O telhado é suicídio. A fumaça lá em cima é tão densa que tem sua própria gravidade. \nTenho uns equipamentos sobressalentes que tirei dos guardas apagados, mas vai te custar a sucata que você pegou.\"");
        
        System.out.println("\n[" + jogador.nome + "]: \"Como você consegue hackear a VOIDCorp se eles têm o monopólio da tecnologia?\"");
        System.out.println("\n[Lara]: \"Eles têm o dinheiro, nós temos o desespero. Eu criei um vírus ecológico. \nEle usa a rede elétrica deles para plantar 'sementes' de código que desligam os exaustores de segurança. \nMas o bicho lá em cima... o Dragão... ele está fora do sistema. Você terá que lidar com aquilo no mano a mano.\"");
        pausar(1000);
    }

    public static void bossSmogadon(Jogador jogador) {
        System.out.println("\n==================================================");
        System.out.println("      O CLÍMAX: O EMBATE NO TELHADO DE ZINCO      ");
        System.out.println("==================================================");
        System.out.println("\nO ar no topo da VOIDCorp é uma massa sólida de fuligem. O Smogadon emerge da chaminé central: um dragão colossal feito de fumaça densa, com escamas de metal retorcido e olhos que brilham como brasas de fornalha.");
        
        Inimigo dragao = new Inimigo(" Smogadon", 150, 7, 3, 14, "respira uma nuvem de poluição ácida");

        System.out.println("\n--- O Embate de Ideologias ---");
        System.out.println("[Smogadon]: \"TOLO. SE VOCÊ ME DESTRUIR, AS FÁBRICAS PARAM. OS EMPREGOS ACABAM. A CIDADE MORRE DE FOME. EU SOU A ENGRENAGEM QUE OS MANTÉM VIVOS!\"");
        
        System.out.println("\nEscolhas do Jogador: ");
        System.out.println("[1 - Determinação]: \"Sua tirania termina aqui. Eu sou o escudo daqueles que você tentou sufocar.\"");
        System.out.println("[2 - Força]: \"Você fala demais nuvem de fumaça. Vamos ver se suas engrenagens aguentam o meu soco.\"");
        System.out.println("[3 - Mana]: \"Sente isso? É a sua coesão molecular falhando. \nVou transformar esse seu 'corpo' em uma lição de química elementar!\"");
        
        System.out.print("\nSua escolha: ");
        int t1 = lerInteiroEntre(1, 3);
        
        switch (t1) {
            case 1 -> {
                System.out.println("\n[Efeito]: O Dragão vacila ao processar o paradoxo. + 10 de resiliência (HP Curado).");
                jogador.hp = Math.min(jogador.hp + 10, jogador.maxHp);
            }
            case 2 -> {
                System.out.println("\n[Efeito]: Smogadon ruge e ataca com Chuva Ácida, reduzindo sua armadura em 2 pontos.");
                if (jogador.armaduraEquipada != null) jogador.armaduraEquipada.defesaBonus = Math.max(0, jogador.armaduraEquipada.defesaBonus - 2);
            }
            case 3 -> {
                System.out.println("\n[Efeito]: A química abala as estruturas do dragão. (-2 Defesa no Dragão)");
                dragao.defesaBase -= 2;
            }
            default -> {
            }
        }
        
        pausar(1000);

        System.out.println("\n--- O Peso das Alianças ---");
        System.out.println("A vida do Dragão oscila. Ele tenta se recompor sugando a fumaça das chaminés ao redor.");
        System.out.println("\n[Smogadon]: \"VEJA ESTE MUNDO! É CINZA, É EFICIENTE! POR QUE LUTAR POR UMA ÁRVORE QUE NEM SEQUER CONSEGUE RESPIRAR SEM A MINHA AJUDA?\"");
        
        System.out.println("\nEscolhas baseadas no seu progresso: ");
        switch (jogador.classe) {
            case "Ativista" ->                 {
                    System.out.println("\n[Ativista - O Muro de Aetheria]");
                    System.out.println("[Foco]: Proteção e Contra-ataque Ideológico.");
                    System.out.println("[1 - (Lara)]: \"Eficiência sem vida é apenas uma tumba de metal! Lara, sature os exaustores agora!\"");
                    System.out.println("[2 - (Beto)]: \"Você não vai tocar em mais nada!\"");
                    System.out.println("[3 - (Poder Puro)]: \"O sacrifício termina aqui!\"");
                    System.out.print("\nSua ação (1-3): ");
                    int t2 = lerInteiroEntre(1, 3);
                    if (t2 == 1) {
                        System.out.println("\nO vírus de Lara inverte a pressão. \nAs chaminés, em vez de alimentar o dragão, explodem para dentro dele em chamas verdes. (Dano Massivo no Chefe!)");
                        dragao.receberDano(40);
                    } else if (t2 == 2) {
                        System.out.println("\nVocê lança os cabos de retenção de Beto, ancorando o dragão ao chão de zinco. \nEle fica imobilizado enquanto você brilha com uma aura de resistência. (Dragão perde Força!)");
                        dragao.FOR -= 3;
                    } else if (t2 == 3) {
                        System.out.println("\nVocê golpeia o solo; raízes de carvalho-ferro brotam do concreto, criando uma barreira que drena a poluição do monstro e o perfura. (Aumenta sua Defesa!)");
                        if(jogador.armaduraEquipada != null) jogador.armaduraEquipada.defesaBonus += 4;
                    }                      }
            case "Lutador de MMA" ->                 {
                    System.out.println("\n[Lutador de MMA - O Demolidor]");
                    System.out.println("[Foco]: Impacto e Destruição de Engrenagens.");
                    System.out.println("[1 - (Lara)]: \"Gosto de alvos que brilham. Lara, acenda o pavio!\"");
                    System.out.println("[2 - (Beto)]: \"Sucata com sucata. É onde você pertence!\"");
                    System.out.println("[3 - (Poder Puro)]: \"Cale a boca e sinta a gravidade!\"");
                    System.out.print("\nSua ação (1-3): ");
                    int t2 = lerInteiroEntre(1, 3);
                    if (t2 == 1) {
                        System.out.println("\nO vírus sobrecarrega o núcleo. \nVocê salta sobre a chaminé instável e usa o impacto da explosão para desferir um soco supersônico no peito do dragão. (Dano Massivo no Chefe!)");
                        dragao.receberDano(40);
                    } else if (t2 == 2) {
                        System.out.println("\nVocê arremessa uma granada de estilhaços de Beto nas juntas das asas. \nO metal retorcido trava os pistões do monstro, impedindo-o de voar. (Dragão perde Força e Defesa!)");
                        dragao.FOR -= 2; dragao.defesaBase -= 2;
                    } else if (t2 == 3) {
                        System.out.println("\nVocê canaliza energia telúrica nos punhos. \nAo socar o telhado, ondas de choque sísmico quebram as pernas de metal do Smogadon. (Sua Força Aumenta!)");
                        jogador.FOR += 3;
                    }                      }
            default ->                 {
                    System.out.println("\n[Químico - O Catalisador]");
                    System.out.println("[Foco]: Manipulação de Matéria e Gases.");
                    System.out.println("[1 - (Lara)]: \"Vou transformar seu precioso 'progresso' em um reagente volátil. Lara, libere o código!\"");
                    System.out.println("[2 - (Beto)]: \"Suas ligas metálicas são patéticas. Vamos acelerar a oxidação.\"");
                    System.out.println("[3 - (Poder Puro)]: \"Vou reescrever sua fórmula até que reste apenas o nada.\"");
                    System.out.print("\nSua ação (1-3): ");
                    int t2 = lerInteiroEntre(1, 3);
                    switch (t2) {
                        case 1 -> {
                            System.out.println("\nO vírus altera a composição química da fumaça. \nAs chaminés lançam um gás inflamável que você incendeia com um estalo de dedos, causando uma combustão interna no Boss. (Dano Massivo no Chefe!)");
                            dragao.receberDano(40);
                        }
                        case 2 -> {
                            System.out.println("\nVocê mistura a sucata de Beto com um solvente corrosivo. \nAo lançar no dragão, o metal dele começa a \"envelhecer\" séculos em segundos, travando seus movimentos. (Dragão perde Defesa!)");
                            dragao.defesaBase -= 4;
                        }
                        case 3 -> {
                            System.out.println("\nVocê transmuta o ar ao redor do dragão em oxigênio puro e denso, sufocando o núcleo de vácuo e fazendo as escamas de fumaça evaporarem. (Sua Magia Aumenta!)");
                            jogador.MAG += 4;
                        }
                        default -> {
                        }
                    }                      }
        }
        
        pausar(1000);

        System.out.println("\nO Smogadon ruge enfurecido. Chegou a hora do confronto final!");
        combate(jogador, dragao);

        if (jogador.estaVivo()) {
            exibirFinais(jogador);
        }
    }

    public static void exibirFinais(Jogador jogador) {
        System.out.println("\n==================================================");
        System.out.println("                 TURNO FINAL: O VEREDITO          ");
        System.out.println("==================================================");
        System.out.println("\nO Smogadon está desmoronando. A fumaça que o compõe começa a dissipar, revelando um núcleo de energia instável e negra. ");
        System.out.println("\n[Smogadon]: (Voz falhando, soando como rádio fora de sintonia) \"VOCÊ NÃO PODE... PARAR O FUTURO... O PROGRESSO... EXIGE... SACRIFÍCIO...\" ");
        
        System.out.println("\nEscolha o seu Final: ");
        System.out.println("[1 - Final da Esperança (Caminho do Orvalho)]");
        System.out.println("[2 - Final da Retribuição (Caminho da Força)]");
        System.out.println("[3 - Final Tecnológico (Caminho da Lara)]");
        
        System.out.print("\nSua decisão: ");
        int finalEscolhido = lerInteiroEntre(1, 3);
        
        switch (finalEscolhido) {
            case 1 -> {
                System.out.println("\n["+ jogador.nome +"]: \"Eu não estou parando o futuro. Estou garantindo que tenhamos um.\"");
                System.out.println("\nVocê derrama o Orvalho Puro no núcleo. A fumaça negra se torna vapor branco. \nA chuva começa a cair, mas pela primeira vez em décadas, é água limpa. A árvore na estufa floresce instantaneamente. ");
            }
            case 2 -> {
                System.out.println("\n["+ jogador.nome +"]: \"O único sacrifício aqui será você. Pela floresta, pelas águas e pelo Mestre!\"");
                System.out.println("\nVocê acerta núcleo e canaliza toda a poluição para dentro de si mesmo para dissipá-la. \nA fábrica explode, e você emerge das cinzas como o novo guardião de uma terra em reconstrução. ");
            }
            case 3 -> {
                System.out.println("\n["+ jogador.nome +"]: \"O futuro não pertence a corporações, pertence aos que o constroem.\"");
                System.out.println("\nVocê usa o deck de Lara para reformatar a inteligência do Dragão, transformando a VOIDCorp em uma usina de filtragem de ar. \nO Smogadon se torna uma estátua de ferro inerte, um monumento ao erro humano. ");

            }
            default -> {
            }
        }

        pausar(1000);

        System.out.println("\n==================================================");
        System.out.println("                   PÓS-CRÉDITOS                   ");
        System.out.println("==================================================");
        System.out.println("\nUma pequena folha verde brota em uma fenda de asfalto na frente da fábrica desativada. \nO jogo termina com o som de pássaros retornando a Aetheria.");
    }
}