import java.util.*;
import java.util.stream.*;

public class Campeonato {

    static class Time {
        String nome;
        int pontos = 0;
        int vitorias = 0;
        int empates = 0;
        int derrotas = 0;
        int golsPro = 0;
        int golsContra = 0;

        public Time(String nome) {
            this.nome = nome;
        }

        int saldoGols() {
            return golsPro - golsContra;
        }

        String getCategoria() {
            int pts = pontos;

            switch (pts) {
                case 20: case 21: case 22: case 23: case 24: case 25:
                    return "LÍDER";
                default:
                    if (pts >= 14) return "G4";
                    else if (pts >= 8) return "MEIO DE TABELA";
                    else if (pts >= 4) return "ALERTA";
                    else return "REBAIXAMENTO";
            }
        }
    }

    static String[] parsearPartida(String linha) {
        String[] partes = linha.split(":");

        if (partes.length != 4) {
            System.out.println("[ERRO] Linha inválida: " + linha);
            return null;
        }

        for (int i = 0; i < partes.length; i++) {
            partes[i] = partes[i].trim().toUpperCase();
        }

        return partes;
    }

    public static void main(String[] args) {

        String[] partidas = {
            "Flamengo:3:1:Palmeiras",
            "Corinthians:0:0:São Paulo",
            "Atletico-MG:2:2:Fluminense",
            "Palmeiras:1:0:Corinthians",
            "São Paulo:3:2:Flamengo",
            "Fluminense:0:1:Atletico-MG",
            "Flamengo:2:0:Corinthians",
            "Palmeiras:4:1:Fluminense",
            "São Paulo:0:0:Atletico-MG",
            "Corinthians:1:3:Fluminense",
            "Atletico-MG:0:2:Flamengo",
            "Fluminense:1:1:São Paulo"
        };

        Map<String, Time> tabela = new HashMap<>();

        int i = 0;


        while (i < partidas.length) {

            String[] dados = parsearPartida(partidas[i]);
            i++;

            if (dados == null) continue;

            String casa = dados[0];
            int golsCasa = Integer.parseInt(dados[1]);
            int golsFora = Integer.parseInt(dados[2]);
            String fora = dados[3];

            tabela.putIfAbsent(casa, new Time(casa));
            tabela.putIfAbsent(fora, new Time(fora));

            Time tCasa = tabela.get(casa);
            Time tFora = tabela.get(fora);

            tCasa.golsPro += golsCasa;
            tCasa.golsContra += golsFora;

            tFora.golsPro += golsFora;
            tFora.golsContra += golsCasa;

            if (golsCasa > golsFora) {
                tCasa.pontos += 3;
                tCasa.vitorias++;
                tFora.derrotas++;
            } else if (golsCasa < golsFora) {
                tFora.pontos += 3;
                tFora.vitorias++;
                tCasa.derrotas++;
            } else {
                tCasa.pontos++;
                tFora.pontos++;
                tCasa.empates++;
                tFora.empates++;
            }
        }


        System.out.println("\n=== ANÁLISES ===");

        tabela.values().stream()
            .max(Comparator.comparingInt(t -> t.golsPro))
            .ifPresent(t -> System.out.println("Maior ataque: " + t.nome));

        double media = Arrays.stream(partidas)
            .map(Campeonato::parsearPartida)
            .filter(Objects::nonNull)
            .mapToInt(p -> Integer.parseInt(p[1]) + Integer.parseInt(p[2]))
            .average()
            .orElse(0);

        System.out.printf("Média de gols: %.2f\n", media);

        List<Time> rebaixados = tabela.values().stream()
            .filter(t -> t.pontos < 4)
            .collect(Collectors.toList());

        System.out.println("Zona de rebaixamento:");
        rebaixados.forEach(t -> System.out.println(t.nome));

        List<Time> classificados = tabela.values().stream()
            .sorted(Comparator.comparingInt((Time t) -> t.pontos).reversed())
            .collect(Collectors.toList());


        System.out.println("\n=== CAMPEONATO BRASILEIRO 2026 ===");
        System.out.println("POS | TIME         | PTS | V | E | D | SG | CATEGORIA");
        System.out.println("-----------------------------------------------------");

        int pos = 1;

        for (Time t : classificados) {
            String saldo = t.saldoGols() >= 0 ?
                "+" + t.saldoGols() : String.valueOf(t.saldoGols());

            System.out.println(String.format(
                "%2d | %-12s | %3d | %2d | %2d | %2d | %3s | %s",
                pos++,
                t.nome,
                t.pontos,
                t.vitorias,
                t.empates,
                t.derrotas,
                saldo,
                t.getCategoria()
            ));
        }
    }
}