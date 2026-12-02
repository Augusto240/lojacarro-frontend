package br.org.edu.ifrn.lojacarro.e2e;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LojaCarroNoNavegadorTest extends TesteNoNavegador {

    private static final String ADMIN = "admin@lojacarro.com";
    private static final String CLIENTE = "maria@email.com";
    private static final String SENHA_ADMIN = "admin123";
    private static final String SENHA_CLIENTE = "cliente123";
    private static final String MODELO = "Selenium " + LocalTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));

    @Test
    @Order(1)
    void visitanteVeOCatalogoSemFazerLogin() {
        abrir("/");
        clicar(By.linkText("Ver catálogo"));

        esperarTexto("Encontre o seu carro");
        assertTrue(navegador.getCurrentUrl().endsWith("/veiculos"));
    }

    @Test
    @Order(2)
    void loginComSenhaErradaMostraMensagem() {
        entrar(ADMIN, "senha-errada");

        esperarTexto("E-mail ou senha incorretos");
        assertTrue(navegador.getCurrentUrl().contains("/login"));
    }

    @Test
    @Order(3)
    void clienteNaoEntraNoPainelDoAdministrador() {
        entrar(CLIENTE, SENHA_CLIENTE);
        espera.until(ExpectedConditions.urlContains("/veiculos"));

        abrir("/admin");

        assertFalse(navegador.getCurrentUrl().contains("/admin"));
    }

    @Test
    @Order(4)
    void administradorNaoSalvaVeiculoSemFoto() {
        entrarComoAdministradorNosVeiculos();
        clicar(By.xpath("//button[contains(., 'Novo veículo')]"));
        preencherVeiculo();

        clicar(By.xpath("//button[text()='Salvar']"));

        esperarTexto("A foto é obrigatória.");
    }

    @Test
    @Order(5)
    void administradorCadastraVeiculoComFoto() {
        entrarComoAdministradorNosVeiculos();
        clicar(By.xpath("//button[contains(., 'Novo veículo')]"));
        preencherVeiculo();

        String foto = Path.of("src/test/resources/carro-teste.png").toAbsolutePath().toString();
        navegador.findElement(By.cssSelector("input[type=file]")).sendKeys(foto);
        esperar(By.cssSelector(".foto-item img"));
        pausa();
        clicar(By.xpath("//button[text()='Salvar']"));

        esperarTexto("Veículo cadastrado");
        esperarTexto(MODELO);
    }

    @Test
    @Order(6)
    void clienteAgendaTestDriveNumHorarioLivre() {
        entrar(CLIENTE, SENHA_CLIENTE);
        espera.until(ExpectedConditions.urlContains("/veiculos"));
        abrirVeiculoDeTeste();

        clicar(By.linkText("Agendar test drive"));
        escolherPrimeiroHorarioLivre();
        clicar(By.xpath("//button[contains(., 'Confirmar test drive')]"));

        esperarTexto("Test drive agendado!");
        espera.until(ExpectedConditions.urlContains("/meus-agendamentos"));
        esperarTexto("Honda " + MODELO);
    }

    @Test
    @Order(7)
    void clienteCancelaOTestDriveEOHorarioFicaLivre() {
        entrar(CLIENTE, SENHA_CLIENTE);
        espera.until(ExpectedConditions.urlContains("/veiculos"));
        clicar(By.linkText("Meus test drives"));
        esperarTexto("Honda " + MODELO);

        WebElement agendamento = navegador.findElement(
                By.xpath("//article[contains(., '" + MODELO + "') and .//button[text()='Cancelar']]"));
        agendamento.findElement(By.xpath(".//button[text()='Cancelar']")).click();
        confirmarAlerta();

        esperarTexto("O horário ficou livre de novo");
    }

    @Test
    @Order(8)
    void administradorDesativaOVeiculoESaiDoCatalogo() {
        entrarComoAdministradorNosVeiculos();
        esperarTexto(MODELO);

        WebElement linha = navegador.findElement(By.xpath("//tr[contains(., '" + MODELO + "')]"));
        linha.findElement(By.xpath(".//button[text()='Desativar']")).click();
        confirmarAlerta();
        esperarTexto("Veículo desativado");

        abrir("/veiculos");
        digitar(By.id("busca"), MODELO);
        clicar(By.xpath("//button[text()='Filtrar']"));
        esperarTexto("Nenhum veículo encontrado");
    }

    private void entrarComoAdministradorNosVeiculos() {
        entrar(ADMIN, SENHA_ADMIN);
        espera.until(ExpectedConditions.urlContains("/admin"));
        clicar(By.linkText("Veículos"));
    }

    private void preencherVeiculo() {
        digitar(By.id("marca"), "Honda");
        digitar(By.id("modelo"), MODELO);
        digitar(By.id("cor"), "Vermelho");
        digitar(By.id("anoFabricacao"), "2024");
        digitar(By.id("anoModelo"), "2025");
        digitar(By.id("quilometragem"), "1500");
        digitar(By.id("preco"), "99900");
        new Select(navegador.findElement(By.id("combustivel"))).selectByVisibleText("Elétrico");
        new Select(navegador.findElement(By.id("transmissao"))).selectByVisibleText("Automática");
        pausa();
    }

    private void abrirVeiculoDeTeste() {
        abrir("/veiculos");
        digitar(By.id("busca"), MODELO);
        clicar(By.xpath("//button[text()='Filtrar']"));
        clicar(By.xpath("//a[contains(@class, 'cartao-veiculo') and contains(., '" + MODELO + "')]"));
        esperarTexto(MODELO);
    }

    private void escolherPrimeiroHorarioLivre() {
        for (int dia = 0; dia < 3; dia++) {
            espera.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".horario")),
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[contains(., 'Ver próximo dia')]"))));

            List<WebElement> livres = navegador.findElements(By.cssSelector(".horario:not([disabled])"));
            if (!livres.isEmpty()) {
                livres.get(0).click();
                pausa();
                return;
            }
            clicar(By.xpath("//button[contains(., 'Ver próximo dia')]"));
        }
        fail("Nenhum horário livre nos próximos dias");
    }
}
