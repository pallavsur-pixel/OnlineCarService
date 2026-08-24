package com.carservice.patterns.chain;

/**
 * Chain of Responsibility Pattern - Chain Builder.
 *
 * Assembles the approval chain in the correct order:
 *
 *   ServiceAdvisorHandler  (cost ≤ ₹5,000)
 *         ↓
 *   SeniorMechanicHandler  (cost ≤ ₹20,000)
 *         ↓
 *   ServiceManagerHandler  (any cost — terminal handler)
 *
 * Usage:
 *   ApprovalHandler chain = ApprovalChainBuilder.buildChain();
 *   ApprovalResult  result = chain.handle(serviceRequest, estimatedCost);
 */
public class ApprovalChainBuilder {

    // Utility class — no instantiation needed
    private ApprovalChainBuilder() {}

    /**
     * Builds and returns the head of the approval chain.
     * Callers interact only with the returned head; the rest of the
     * chain is wired internally and invoked automatically via delegation.
     *
     * @return the first handler in the chain (ServiceAdvisorHandler)
     */
    public static ApprovalHandler buildChain() {
        ApprovalHandler serviceAdvisor  = new ServiceAdvisorHandler();
        ApprovalHandler seniorMechanic  = new SeniorMechanicHandler();
        ApprovalHandler serviceManager  = new ServiceManagerHandler();

        // Wire the chain: advisor → mechanic → manager
        serviceAdvisor.setNext(seniorMechanic);
        seniorMechanic.setNext(serviceManager);

        return serviceAdvisor;
    }
}
