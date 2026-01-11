CREATE TABLE IF NOT EXISTS encoded_files (
    id INT NOT NULL AUTO_INCREMENT,
    file_name VARCHAR(255),
    content LONGTEXT,
    PRIMARY KEY (id)
);