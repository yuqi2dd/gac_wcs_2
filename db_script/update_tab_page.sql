UPDATE CT_TAB_PAGE_NEW
   SET TAB_PAGE_URL = '/case-manager/collection-tasks/tabs/case-info'
 WHERE TAB_PAGE_CODE = 'tab_caseInfo';

UPDATE CT_TAB_PAGE_NEW
   SET TAB_PAGE_URL = '/tab-page/collection-history'
 WHERE TAB_PAGE_CODE = 'tab_collectionHistory';
