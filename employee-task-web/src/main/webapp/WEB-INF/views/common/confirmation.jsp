<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="modal-overlay modal-overlay-top" id="confirmModal" role="dialog" aria-modal="true"
     aria-describedby="confirmModalMessage" aria-hidden="true">
    <div class="modal-dialog modal-dialog-simple">
        <div class="modal-header-themed">
            <button type="button" class="modal-close-icon" id="confirmCloseIconBtn" aria-label="Close modal">&times;</button>
        </div>
        <div class="modal-body-simple">
            <p class="modal-message" id="confirmModalMessage">
                Are you sure you want to delete this task?
            </p>
        </div>
        <div class="modal-footer-simple">
            <button type="button" class="btn btn-outline btn-sm" id="confirmCancelBtn">No</button>
            <button type="button" class="btn btn-danger btn-sm" id="confirmAcceptBtn">Yes</button>
        </div>
    </div>
</div>
