
-- =========================================================
-- GLMS PROJECT
-- SCHEME MASTER - ORACLE STORED PROCEDURES
-- Database Schema: UFC
-- =========================================================


-- =========================================================
-- 1. INSERT SCHEME MASTER
-- Procedure: SP_INSERT_SCHEME_MASTER
-- Purpose: Insert scheme and return generated ID
-- =========================================================

CREATE OR REPLACE PROCEDURE SP_INSERT_SCHEME_MASTER
(
    P_SCHEME_MODE          IN  VARCHAR2,
    P_PFMS_MODEL_TYPE      IN  VARCHAR2,
    P_SCHEME_TYPE          IN  VARCHAR2,
    P_SCHEME_NAME          IN  VARCHAR2,
    P_SCHEME_CODE          IN  VARCHAR2,
    P_STATUS               IN  VARCHAR2,
    P_STATE_CONTRIBUTION   IN  NUMBER,
    P_CENTRAL_CONTRIBUTION IN  NUMBER,
    P_DOCUMENT_UPLOAD      IN  VARCHAR2,
    P_REMARKS1             IN  CLOB,
    P_GENERATED_ID         OUT NUMBER
)
AS
BEGIN

    -- Generate new scheme ID
    SELECT SEQ_SCHEME_MASTER.NEXTVAL
    INTO P_GENERATED_ID
    FROM DUAL;

    -- Insert scheme record
    INSERT INTO SCHEME_MASTER
    (
        ID,
        SCHEME_MODE,
        PFMS_MODEL_TYPE,
        SCHEME_TYPE,
        SCHEME_NAME,
        SCHEME_CODE,
        STATUS,
        STATE_CONTRIBUTION,
        CENTRAL_CONTRIBUTION,
        DOCUMENT_UPLOAD,
        REMARKS1
    )
    VALUES
    (
        P_GENERATED_ID,
        P_SCHEME_MODE,
        P_PFMS_MODEL_TYPE,
        P_SCHEME_TYPE,
        P_SCHEME_NAME,
        P_SCHEME_CODE,
        P_STATUS,
        P_STATE_CONTRIBUTION,
        P_CENTRAL_CONTRIBUTION,
        P_DOCUMENT_UPLOAD,
        P_REMARKS1
    );

END SP_INSERT_SCHEME_MASTER;
/


-- =========================================================
-- 2. SEARCH SCHEME MASTER
-- Procedure: SP_SEARCH_SCHEME_MASTER
-- Purpose: Search with filters and pagination
-- =========================================================

CREATE OR REPLACE PROCEDURE SP_SEARCH_SCHEME_MASTER
(
    P_SCHEME_CODE     IN VARCHAR2,
    P_SCHEME_NAME     IN VARCHAR2,
    P_SCHEME_MODE     IN VARCHAR2,
    P_PFMS_MODEL_TYPE IN VARCHAR2,
    P_SCHEME_TYPE     IN VARCHAR2,
    P_STATUS          IN VARCHAR2,
    P_PAGE            IN NUMBER,
    P_SIZE            IN NUMBER,
    P_TOTAL_ELEMENTS  OUT NUMBER,
    P_RESULT          OUT SYS_REFCURSOR
)
AS
    V_PAGE NUMBER := NVL(P_PAGE, 0);
    V_SIZE NUMBER := NVL(P_SIZE, 10);
BEGIN

    -- Validate pagination
    IF V_PAGE < 0 OR V_SIZE <= 0 THEN
        RAISE_APPLICATION_ERROR(
            -20003,
            'Invalid page or page size'
        );
    END IF;

    -- Count matching records
    SELECT COUNT(*)
    INTO P_TOTAL_ELEMENTS
    FROM SCHEME_MASTER
    WHERE
        (P_SCHEME_CODE IS NULL
         OR UPPER(SCHEME_CODE) LIKE
            '%' || UPPER(TRIM(P_SCHEME_CODE)) || '%')

        AND
        (P_SCHEME_NAME IS NULL
         OR UPPER(SCHEME_NAME) LIKE
            '%' || UPPER(TRIM(P_SCHEME_NAME)) || '%')

        AND
        (P_SCHEME_MODE IS NULL
         OR SCHEME_MODE = P_SCHEME_MODE)

        AND
        (P_PFMS_MODEL_TYPE IS NULL
         OR PFMS_MODEL_TYPE = P_PFMS_MODEL_TYPE)

        AND
        (P_SCHEME_TYPE IS NULL
         OR SCHEME_TYPE = P_SCHEME_TYPE)

        AND
        (P_STATUS IS NULL
         OR STATUS = P_STATUS);


    -- Return paginated search results
    OPEN P_RESULT FOR

        SELECT *
        FROM
        (
            SELECT
                ID,
                SCHEME_MODE,
                PFMS_MODEL_TYPE,
                SCHEME_TYPE,
                SCHEME_NAME,
                SCHEME_CODE,
                STATUS,
                STATE_CONTRIBUTION,
                CENTRAL_CONTRIBUTION,
                TOTAL,
                DOCUMENT_UPLOAD,
                REMARKS1,

                ROW_NUMBER() OVER (
                    ORDER BY ID DESC
                ) AS RN

            FROM SCHEME_MASTER

            WHERE
                (P_SCHEME_CODE IS NULL
                 OR UPPER(SCHEME_CODE) LIKE
                    '%' || UPPER(TRIM(P_SCHEME_CODE)) || '%')

                AND
                (P_SCHEME_NAME IS NULL
                 OR UPPER(SCHEME_NAME) LIKE
                    '%' || UPPER(TRIM(P_SCHEME_NAME)) || '%')

                AND
                (P_SCHEME_MODE IS NULL
                 OR SCHEME_MODE = P_SCHEME_MODE)

                AND
                (P_PFMS_MODEL_TYPE IS NULL
                 OR PFMS_MODEL_TYPE = P_PFMS_MODEL_TYPE)

                AND
                (P_SCHEME_TYPE IS NULL
                 OR SCHEME_TYPE = P_SCHEME_TYPE)

                AND
                (P_STATUS IS NULL
                 OR STATUS = P_STATUS)
        )
        WHERE RN > (V_PAGE * V_SIZE)
          AND RN <= ((V_PAGE + 1) * V_SIZE);

END SP_SEARCH_SCHEME_MASTER;
/


-- =========================================================
-- 3. GET SCHEME MASTER BY ID
-- Procedure: SP_GET_SCHEME_MASTER_BY_ID
-- Purpose: Retrieve one scheme using its ID
-- =========================================================

CREATE OR REPLACE PROCEDURE SP_GET_SCHEME_MASTER_BY_ID
(
    P_ID     IN NUMBER,
    P_RESULT OUT SYS_REFCURSOR
)
AS
BEGIN

    OPEN P_RESULT FOR

        SELECT
            ID,
            SCHEME_MODE,
            PFMS_MODEL_TYPE,
            SCHEME_TYPE,
            SCHEME_NAME,
            SCHEME_CODE,
            STATUS,
            STATE_CONTRIBUTION,
            CENTRAL_CONTRIBUTION,
            TOTAL,
            DOCUMENT_UPLOAD,
            REMARKS1

        FROM SCHEME_MASTER

        WHERE ID = P_ID;

END SP_GET_SCHEME_MASTER_BY_ID;
/



CREATE OR REPLACE PROCEDURE SP_UPDATE_SCHEME_MASTER
(
    P_ID                   IN  NUMBER,
    P_SCHEME_MODE          IN  VARCHAR2,
    P_PFMS_MODEL_TYPE      IN  VARCHAR2,
    P_SCHEME_TYPE          IN  VARCHAR2,
    P_SCHEME_NAME          IN  VARCHAR2,
    P_SCHEME_CODE          IN  VARCHAR2,
    P_STATUS               IN  VARCHAR2,
    P_STATE_CONTRIBUTION   IN  NUMBER,
    P_CENTRAL_CONTRIBUTION IN  NUMBER,
    P_DOCUMENT_UPLOAD      IN  VARCHAR2,
    P_REMARKS1             IN  CLOB,
    P_UPDATED_ROWS         OUT NUMBER
)
AS
BEGIN
    UPDATE SCHEME_MASTER
    SET
        SCHEME_MODE          = P_SCHEME_MODE,
        PFMS_MODEL_TYPE      = P_PFMS_MODEL_TYPE,
        SCHEME_TYPE          = P_SCHEME_TYPE,
        SCHEME_NAME          = P_SCHEME_NAME,
        SCHEME_CODE          = P_SCHEME_CODE,
        STATUS               = P_STATUS,
        STATE_CONTRIBUTION   = P_STATE_CONTRIBUTION,
        CENTRAL_CONTRIBUTION = P_CENTRAL_CONTRIBUTION,
        DOCUMENT_UPLOAD      = P_DOCUMENT_UPLOAD,
        REMARKS1             = P_REMARKS1
    WHERE ID = P_ID;

    P_UPDATED_ROWS := SQL%ROWCOUNT;
END SP_UPDATE_SCHEME_MASTER;
/
