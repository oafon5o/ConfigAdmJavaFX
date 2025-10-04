package com.example.subflowconfigadm.controller;

import com.example.subflowconfigadm.model.DAO.EnderecoDAO;
import com.example.subflowconfigadm.model.Endereco;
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

public class TesteApiBancoController {
    @FXML
    private TextArea txtEndereco;

    @FXML
    private TextField txtCep;

    public void consultarCep(ActionEvent event){

        //Como fazer um alert

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Dados Digitados");
        alert.setHeaderText(null);
        alert.setContentText("Cep" + txtCep.getText());


        alert.showAndWait();


        try {


            var urlEndereco = "https://viacep.com.br/ws/" + txtCep.getText() +"/json/";

            URL url = new URL(urlEndereco); //criando endereco
            HttpURLConnection com = (HttpURLConnection) url.openConnection(); //conectando
            com.setRequestMethod("GET"); //setando um metodo
            com.setDoOutput(true); //esperando uma resposta
            com.setRequestProperty("Content-Type", "application/json"); //setando propriedades


            //Criar um Json via texto, contatenar texto com os valores da minha variavel

//            String json = String.format(" {\"email\": \"%s\" \"email\": \"%s\"} ", txtCep.getText(),txtEndereco.getText());
//
            //escrever no corpo da minha requisicao

//            try(OutputStream os = com.getOutputStream()) {
//                os.write(json.getBytes());
//            }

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
                txtEndereco.setText(response.toString());

                salvarEndereco(response.toString(), txtCep.getText()); //salva o endereco no banco
            }
            com.disconnect();

        } catch (Exception e){

        }

    }

    public void voltar(ActionEvent event) throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/subflowconfigadm/menu-view.fxml"));
        Scene scene = new Scene(loader.load());
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        stage.setScene(scene);
    }

    private boolean salvarEndereco(String endereco, String cep){

        try{
            EntityManager entityManager = JPAUtils.getEntityManager();

            EnderecoDAO enderecoDAO = new EnderecoDAO(entityManager);

            Endereco enderecoBanco = new Endereco();
            enderecoBanco.setEndereco(endereco);
            enderecoBanco.setCep(cep);

            enderecoDAO.salvar(enderecoBanco);

            return true;
        }catch (Exception e){
            return false;
        }

    }
}
