package com.aicodereview.entity;

public enum AnalysisStatus {

	PENDING, // Analysis not started
	PROCESSING, // Currently being analyzed
	COMPLETED, // Analysis finished successfully
	FAILED // Analysis failed with error

}
