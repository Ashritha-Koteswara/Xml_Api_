# XML Upload Processing System

## Overview

This project is a Dropwizard-based REST API that accepts XML file uploads, parses the XML content, and stores the extracted data into a MySQL database.

## Technologies Used

* Java
* Dropwizard
* JDBC
* MySQL
* HTML
* CSS
* JavaScript
* Git

## Features

* Upload XML files through a web UI
* Multipart file upload support
* XML parsing using DOM Parser
* Database persistence using JDBC
* Duplicate Id validation
* Layered architecture (Resource → Service → Repository)

## Project Flow

User Uploads XML File
↓
Frontend (HTML/CSS/JS)
↓
Dropwizard Upload API
↓
XML Parser
↓
Repository Layer
↓
MySQL Database

## API Endpoint

POST /upload

Content-Type:
multipart/form-data

Form Field:
file

## How to Run

1. Build the project

mvn clean package

2. Start the application

java -jar target/<jar-file-name>.jar server config.yml

3. Open the UI and upload an XML file.


