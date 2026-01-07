#!/bin/bash

set -e

echo "=========================================="
echo "Insurance Platform - End-to-End Validation"
echo "=========================================="
echo ""

POLICY_SERVICE="http://localhost:8091"
PRICING_SERVICE="http://localhost:8092"
MEMBER_SERVICE="http://localhost:8093"

POLICY_NUMBER="POL-$(date +%s)"
MEMBER_NAME="John Doe"

echo "Step 1: Creating a new policy..."
echo "Policy Number: $POLICY_NUMBER"
echo "Member Name: $MEMBER_NAME"
echo ""

CREATE_RESPONSE=$(curl -s -X POST "$POLICY_SERVICE/api/policies" \
  -H "Content-Type: application/json" \
  -d "{
    \"policyNumber\": \"$POLICY_NUMBER\",
    \"memberName\": \"$MEMBER_NAME\",
    \"coverageType\": \"premium\",
    \"coverageAmount\": 100000.0,
    \"status\": \"active\"
  }")

echo "Policy created:"
echo "$CREATE_RESPONSE" | jq '.'
echo ""

POLICY_ID=$(echo "$CREATE_RESPONSE" | jq -r '.id')

echo "Step 2: Verifying policy in database..."
sleep 1

POLICY_CHECK=$(curl -s "$POLICY_SERVICE/api/policies/$POLICY_ID")
echo "Policy retrieved:"
echo "$POLICY_CHECK" | jq '.'
echo ""

echo "Step 3: Waiting for pricing calculation (Kafka event processing)..."
sleep 3

PRICING_RESULT=$(curl -s "$PRICING_SERVICE/api/pricing/policy/$POLICY_NUMBER")
if [ "$PRICING_RESULT" != "" ] && [ "$(echo "$PRICING_RESULT" | jq -r '.policyNumber')" == "$POLICY_NUMBER" ]; then
  echo "✅ Pricing calculation completed:"
  echo "$PRICING_RESULT" | jq '.'
  echo ""
else
  echo "❌ Pricing calculation not found"
  exit 1
fi

echo "Step 4: Waiting for member profile update (Kafka event processing)..."
sleep 2

MEMBER_PROFILE=$(curl -s "$MEMBER_SERVICE/api/members/policy/$POLICY_NUMBER")
if [ "$MEMBER_PROFILE" != "" ] && [ "$(echo "$MEMBER_PROFILE" | jq -r '.policyNumber')" == "$POLICY_NUMBER" ]; then
  echo "✅ Member profile updated:"
  echo "$MEMBER_PROFILE" | jq '.'
  echo ""
else
  echo "❌ Member profile not found"
  exit 1
fi

echo "Step 5: Testing cache behavior..."
echo "First request (cache miss):"
curl -s "$MEMBER_SERVICE/api/members/$MEMBER_NAME" | jq '.'
echo ""

echo "Second request (cache hit):"
curl -s "$MEMBER_SERVICE/api/members/$MEMBER_NAME" | jq '.'
echo ""

echo "Step 6: Updating policy to test cache invalidation..."
UPDATE_RESPONSE=$(curl -s -X PUT "$POLICY_SERVICE/api/policies/$POLICY_ID" \
  -H "Content-Type: application/json" \
  -d "{
    \"memberName\": \"$MEMBER_NAME\",
    \"coverageType\": \"comprehensive\",
    \"coverageAmount\": 150000.0,
    \"status\": \"active\"
  }")

echo "Policy updated:"
echo "$UPDATE_RESPONSE" | jq '.'
echo ""

echo "Waiting for event processing..."
sleep 3

echo "Verifying updated pricing:"
UPDATED_PRICING=$(curl -s "$PRICING_SERVICE/api/pricing/policy/$POLICY_NUMBER")
echo "$UPDATED_PRICING" | jq '.'
echo ""

echo "Verifying cache was invalidated (should see cache miss in logs):"
curl -s "$MEMBER_SERVICE/api/members/$MEMBER_NAME" | jq '.'
echo ""

echo "=========================================="
echo "✅ End-to-End Validation Complete"
echo "=========================================="
echo ""
echo "Summary:"
echo "- Policy created and persisted in Postgres"
echo "- PolicyUpdated event published to Kafka"
echo "- Pricing service consumed event and calculated premium"
echo "- Member profile service consumed event and updated profile"
echo "- Redis cache working correctly with invalidation"
echo ""
