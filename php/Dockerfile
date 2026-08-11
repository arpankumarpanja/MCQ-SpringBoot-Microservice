FROM php:8.2-apache

RUN docker-php-ext-install mysqli pdo pdo_mysql

COPY php/adminer.php /var/www/html/adminer.php
COPY php/index.php /var/www/html/index.php

EXPOSE 80