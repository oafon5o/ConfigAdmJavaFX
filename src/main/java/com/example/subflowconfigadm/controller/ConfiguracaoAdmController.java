package com.example.subflowconfigadm.controller;

import com.example.subflowconfigadm.model.DAO.UsuarioAdmDAO;
import com.example.subflowconfigadm.model.UsuarioAdm;
import com.example.subflowconfigadm.utils.JPAUtils;
import jakarta.persistence.EntityManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ConfiguracaoAdmController {

    @FXML
    private TextArea txtNome;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtSenha;

    public void voltar (ActionEvent event) throws Exception{
        FXMLLoader loaderTeste = new FXMLLoader(getClass().getResource("/com/example/subflowconfigadm/menu-view.fxml"));
        Scene sceneTeste = new Scene(loaderTeste.load()); //Scene passe o loader
        Stage stageTeste = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stageTeste.setScene(sceneTeste);
    }

    private boolean salvarUsuarioAdm(String nome, String email, String senha){

        try{
            EntityManager entityManager = JPAUtils.getEntityManager();

            UsuarioAdmDAO usuarioAdmDAO = new UsuarioAdmDAO(entityManager);

            UsuarioAdm usuarioAdmBanco = new UsuarioAdm();
            usuarioAdmBanco.setNome(nome);
            usuarioAdmBanco.setEmail(email);
            usuarioAdmBanco.setSenha(senha);

            usuarioAdmDAO.salvar(usuarioAdmBanco);

            return true;
        }catch (Exception e){
            return false;
        }

    }

    public void enviarUsuarioAdmBanco(ActionEvent event) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Usuário cadastrado com sucesso!");
        alert.setHeaderText(null);

        alert.showAndWait();

        try {

            var urlSubFlow = "http://localhost:8080/swagger-ui/index.html" + txtNome.getText() + txtEmail.getText() + txtSenha.getText() +"/json/";

            URL url = new URL(urlSubFlow); //criando endereco
            HttpURLConnection com = (HttpURLConnection) url.openConnection(); //conectando
            com.setRequestMethod("POST"); //setando um metodo
            com.setDoOutput(true); //esperando uma resposta
            com.setRequestProperty("Content-Type", "application/json"); //setando propriedades

            //resposta

            int status = com.getResponseCode(); //vai la na api e vai retornar o metodo

            if (status == 200){ //sucesso

                //serve para pegar o conteudo do retorno esse to_do dentro do if
                BufferedReader in = new BufferedReader(new InputStreamReader(com.getInputStream())); // notpad de memoria buffer
                String inputLine;
                StringBuilder response = new StringBuilder();
                while ((inputLine = in.readLine()) != null){
                    response.append(inputLine);
                }
                in.close();
                txtNome.setText(response.toString());
                txtEmail.setText(response.toString());
                txtSenha.setText(response.toString());

                enviarUsuarioAdmBanco(response.toString(), txt.getText()); //salva o endereco no banco
            }
            com.disconnect();

        } catch (Exception e){

        }
    }
}
