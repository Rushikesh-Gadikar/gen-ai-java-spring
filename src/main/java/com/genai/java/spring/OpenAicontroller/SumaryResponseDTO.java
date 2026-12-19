package com.genai.java.spring.OpenAicontroller;

import java.util.List;


public class SumaryResponseDTO {

    List<String> actionItems;
    List<String> decisions;
    String errorMessages;

    /*setters and getters are necessary for setting and returning values of the variables which are
    * mapped using jsongenerator class*/
    public List<String> getActionItems() {
        return actionItems;
    }

    public void setActionItems(List<String> actionItems) {
        this.actionItems = actionItems;
    }

    public List<String> getDecisions() {
        return decisions;
    }

    public void setDecisions(List<String> decisions) {
        this.decisions = decisions;
    }

    public String getErrorMessages() {
        return errorMessages;
    }

    public void setErrorMessages(String errorMessages) {
        this.errorMessages = errorMessages;
    }
}
