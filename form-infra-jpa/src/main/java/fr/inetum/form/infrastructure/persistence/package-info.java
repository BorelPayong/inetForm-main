/**
 * Adaptateurs de persistance, un sous-package par datasource :
 * <ul>
 *     <li>{@code technical} : base Oracle principale (mapping META-INF/orm.xml, Flyway) ;</li>
 *     <li>{@code secondary} : seconde base Oracle (mapping META-INF/orm-secondary.xml).</li>
 * </ul>
 * Pour chaque port du domaine : une interface Spring Data ({@code JpaRepository}) visible du package seulement,
 * et un adaptateur {@code @Repository} qui implemente le port en deleguant a Spring Data.
 */
package fr.inetum.form.infrastructure.persistence;
