/**
 * Repositories Spring Data et adaptateurs de la seconde datasource ({@code datasource.secondary}).
 * Entites mappees dans META-INF/orm-secondary.xml. Les methodes transactionnelles ecrites a la main doivent
 * preciser le gestionnaire : {@code @Transactional(SecondaryDataSourceConfig.TRANSACTION_MANAGER)}.
 */
package fr.inetum.form.infrastructure.persistence.secondary;
