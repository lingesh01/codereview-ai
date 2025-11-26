package com.aicodereview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public class CodeAnalysisRequestDto {
	
	
	  @NotBlank(message = "File name cannot be blank")
	    private String fileName;
	    
	    @NotBlank(message = "Language cannot be blank")
	    private String language;
	    
	    @NotNull(message = "Code cannot be null")
	    @Size(min = 1, max = 100000, message = "Code must be between 1 and 100,000 characters")
	    private String code;
	    
	    // Constructors
	    public CodeAnalysisRequestDto() {}
	    
	    public CodeAnalysisRequestDto(String fileName, String language, String code) {
	        this.fileName = fileName;
	        this.language = language;
	        this.code = code;
	    }
	    
	    // Getters and Setters
	    public String getFileName() { return fileName; }
	    public void setFileName(String fileName) { this.fileName = fileName; }
	    
	    public String getLanguage() { return language; }
	    public void setLanguage(String language) { this.language = language; }
	    
	    public String getCode() { return code; }
	    public void setCode(String code) { this.code = code; }
	
	
	

}
