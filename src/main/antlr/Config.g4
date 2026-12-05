grammar Config;

@header {package ru.mirea.config.grammar;}

document    : declaration* value EOF;
declaration : 'def' NAME ':=' value ';';
value       : OCTAL | array | dictionary | expansion;
array       : 'array' '(' (value (',' value)* ','?)? ')';
dictionary  : '([' (entry (',' entry)* ','?)? '])';
entry       : NAME ':' value;
expansion   : '^{' expression '}';
expression  : atom (operators+=('+' | '-') atom)*;
atom        : '-' atom | OCTAL | DECIMAL | NAME | function
            | '(' expression ')' | array | dictionary | expansion;
function    : ('sqrt' | 'sort') '(' expression ')';

OCTAL       : '0' [oO] [0-7]+;
DECIMAL     : [0-9]+;
NAME        : [_A-Z] [_a-zA-Z0-9]*;
WS          : [ \t\r\n]+ -> skip;
