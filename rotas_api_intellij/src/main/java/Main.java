import static spark.Spark.*;
import com.google.gson.Gson;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main {
    static Gson gson = new Gson();

    public static void main(String[] args) {
        port(4567);

        get("/saudacao", (req, res) -> {
            String nome = req.queryParams("nome");
            if (nome == null) nome = "visitante";
            return "Olá, " + nome + "!";
        });

        get("/datahora", (req, res) -> {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            return sdf.format(new Date());
        });

        Map<Integer, Usuario> usuarios = new HashMap<>();
        usuarios.put(1, new Usuario(1, "Ana", 42));
        usuarios.put(2, new Usuario(2, "Bruno", 17));
        usuarios.put(3, new Usuario(3, "Carlos", 88));

        get("/usuario/:id", (req, res) -> {
            int id = Integer.parseInt(req.params("id"));
            Usuario u = usuarios.get(id);
            if (u == null) {
                res.status(404);
                return "Usuário não encontrado";
            }
            res.type("application/json");
            return gson.toJson(u);
        });

        get("/usuarios", (req, res) -> {
            String nome = req.queryParams("nome");
            List<Usuario> filtrados = new ArrayList<>();
            for (Usuario u : usuarios.values()) {
                if (nome == null || u.nome.toLowerCase().contains(nome.toLowerCase())) {
                    filtrados.add(u);
                }
            }
            res.type("application/json");
            return gson.toJson(filtrados);
        });

        get("/curtidas", (req, res) -> {
            String nome = req.queryParams("usuario");
            int curtidas = (int)(Math.random() * 1000);
            return "Usuário " + nome + " tem " + curtidas + " curtidas.";
        });

        get("/soma", (req, res) -> {
            double a = Double.parseDouble(req.queryParams("a"));
            double b = Double.parseDouble(req.queryParams("b"));
            return "Resultado: " + (a + b);
        });

        get("/fatorial/:n", (req, res) -> {
            int n = Integer.parseInt(req.params("n"));
            long fatorial = 1;
            for (int i = 2; i <= n; i++) fatorial *= i;
            return "Fatorial de " + n + " = " + fatorial;
        });

        get("/boletim/:id", (req, res) -> {
            int id = Integer.parseInt(req.params("id"));
            double[] notas = {7.5, 8.0, 6.5};
            double media = Arrays.stream(notas).average().orElse(0);
            Map<String, Object> boletim = new HashMap<>();
            boletim.put("alunoId", id);
            boletim.put("notas", notas);
            boletim.put("media", media);
            res.type("application/json");
            return gson.toJson(boletim);
        });

        get("/produto/categoria/:cat", (req, res) -> {
            String categoria = req.params("cat");
            Map<String, Double> produtos = Map.of(
                    "mouse", 59.9,
                    "teclado", 149.9,
                    "monitor", 899.0
            );
            Map.Entry<String, Double> maisCaro = produtos.entrySet()
                    .stream().max(Map.Entry.comparingByValue()).orElse(null);
            res.type("application/json");
            return gson.toJson(Map.of("categoria", categoria, "produto", maisCaro));
        });

        get("/estatisticas/:time", (req, res) -> {
            String time = req.params("time");
            Map<String, Object> estat = Map.of(
                    "time", time,
                    "vitorias", (int)(Math.random() * 30),
                    "derrotas", (int)(Math.random() * 10),
                    "empates", (int)(Math.random() * 5)
            );
            res.type("application/json");
            return gson.toJson(estat);
        });
    }

    static class Usuario {
        int id;
        String nome;
        int idade;

        Usuario(int id, String nome, int idade) {
            this.id = id;
            this.nome = nome;
            this.idade = idade;
        }
    }
}
